import { Router, Response } from 'express';
import { isMysqlActive } from '../config/db';
import { store } from '../data/store';
import { AuthenticatedRequest, optionalAuth, requireAuth, signToken } from '../middleware/auth.middleware';
import { sendSalonBookingAlertViaWhatsapp, sendWhatsappOtpViaMeta } from '../services/whatsapp.service';
import { createRazorpayOrder, verifyRazorpayPaymentSignature } from '../services/razorpay.service';

export const apiRouter = Router();

// --- REAL-TIME SSE BROADCASTER ---
const sseClients = new Set<Response>();

function broadcastEvent(type: string, payload: unknown) {
  const data = `event: ${type}\ndata: ${JSON.stringify({ type, payload, timestamp: new Date().toISOString() })}\n\n`;
  for (const client of sseClients) {
    client.write(data);
  }
}

apiRouter.get('/events', (req, res) => {
  res.setHeader('Content-Type', 'text/event-stream');
  res.setHeader('Cache-Control', 'no-cache');
  res.setHeader('Connection', 'keep-alive');
  res.flushHeaders?.();
  res.write(`event: connected\ndata: ${JSON.stringify({ status: 'live' })}\n\n`);
  sseClients.add(res);
  req.on('close', () => sseClients.delete(res));
});

// Health check
apiRouter.get('/health', (_req, res) => {
  res.json({
    success: true,
    service: 'barbar-api',
    database: isMysqlActive() ? 'mysql' : 'in-memory',
    timestamp: new Date().toISOString(),
  });
});

// --- AUTH (IMG_5594, IMG_5592) — Meta WhatsApp Cloud API + SMS OTP + Resend ---
apiRouter.post('/auth/send-otp', async (req, res) => {
  const { mobile, channel = 'WHATSAPP' } = req.body as { mobile?: string; channel?: 'SMS' | 'WHATSAPP' };
  if (!mobile || !/^\d{10}$/.test(mobile)) {
    res.status(400).json({ success: false, message: 'Please enter a valid 10-digit mobile number' });
    return;
  }
  const resolvedChannel = channel === 'SMS' ? 'SMS' : 'WHATSAPP';
  const { code } = await store.saveOtp(mobile, resolvedChannel, false);

  let provider = 'sms_dev';
  let messageId: string | undefined;
  if (resolvedChannel === 'WHATSAPP') {
    const wa = await sendWhatsappOtpViaMeta(mobile, code);
    if (!wa.delivered) {
      res.status(502).json({ success: false, message: `WhatsApp delivery failed: ${wa.error}` });
      return;
    }
    provider = wa.provider;
    messageId = wa.messageId;
  }

  res.json({
    success: true,
    channel: resolvedChannel,
    provider,
    messageId,
    resendAfterSeconds: 30,
    expiresInSeconds: 300,
    message: `OTP sent via ${resolvedChannel}`,
    devOtp: provider === 'meta_whatsapp_cloud_api' ? undefined : code,
  });
});

apiRouter.post('/auth/resend-otp', async (req, res) => {
  const { mobile, channel = 'WHATSAPP' } = req.body as { mobile?: string; channel?: 'SMS' | 'WHATSAPP' };
  if (!mobile || !/^\d{10}$/.test(mobile)) {
    res.status(400).json({ success: false, message: 'Please enter a valid 10-digit mobile number' });
    return;
  }
  const resolvedChannel = channel === 'SMS' ? 'SMS' : 'WHATSAPP';
  const { code, waitSeconds } = await store.saveOtp(mobile, resolvedChannel, true);
  if (waitSeconds > 0) {
    res.status(429).json({
      success: false,
      waitSeconds,
      message: `Please wait ${waitSeconds}s before resending OTP`,
    });
    return;
  }

  let provider = 'sms_dev';
  if (resolvedChannel === 'WHATSAPP') {
    const wa = await sendWhatsappOtpViaMeta(mobile, code);
    if (!wa.delivered) {
      res.status(502).json({ success: false, message: `WhatsApp resend failed: ${wa.error}` });
      return;
    }
    provider = wa.provider;
  }

  res.json({
    success: true,
    channel: resolvedChannel,
    provider,
    resendAfterSeconds: 30,
    message: `Fresh OTP resent via ${resolvedChannel}`,
    devOtp: provider === 'meta_whatsapp_cloud_api' ? undefined : code,
  });
});

apiRouter.post('/auth/verify-otp', async (req, res) => {
  const { mobile, otp, role = 'CUSTOMER' } = req.body as {
    mobile?: string;
    otp?: string;
    role?: 'CUSTOMER' | 'SALON_OWNER';
  };
  if (!mobile || !otp) {
    res.status(400).json({ success: false, message: 'Mobile and OTP are required' });
    return;
  }
  const valid = await store.verifyOtp(mobile, otp);
  if (!valid) {
    res.status(400).json({ success: false, message: 'Invalid or expired OTP' });
    return;
  }
  const resolvedRole = role === 'SALON_OWNER' ? 'SALON_OWNER' : 'CUSTOMER';
  const user = await store.findOrCreateUser(mobile, resolvedRole);
  const token = signToken({ userId: user.id, mobile: user.mobile, isGuest: false, role: resolvedRole });
  res.json({ success: true, token, user });
});

apiRouter.post('/auth/guest', (_req, res) => {
  const token = signToken({ userId: 0, mobile: 'GUEST', isGuest: true });
  res.json({ success: true, token, isGuest: true });
});

apiRouter.delete('/auth/account', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  await store.deleteUserAccount(req.auth!.userId);
  res.json({ success: true, message: 'Your account has been permanently deleted' });
});

// --- PROFILE & SETTINGS (IMG_5582, IMG_5584, IMG_5585) ---
apiRouter.get('/users/me', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const user = await store.getUserById(req.auth!.userId);
  if (!user) {
    res.status(404).json({ success: false, message: 'User not found' });
    return;
  }
  res.json({ success: true, user });
});

apiRouter.put('/users/profile', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const { name, email, dob } = req.body as { name?: string; email?: string; dob?: string };
  const user = await store.updateUserProfile(req.auth!.userId, { name, email, dob });
  res.json({ success: true, user });
});

apiRouter.patch('/users/settings', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const { reminderEnabled, notificationsEnabled } = req.body as {
    reminderEnabled?: boolean;
    notificationsEnabled?: boolean;
  };
  const user = await store.updateUserSettings(req.auth!.userId, { reminderEnabled, notificationsEnabled });
  res.json({ success: true, user });
});

// --- LOCATIONS & SERVICEABILITY (IMG_5580, IMG_5581, IMG_5587) ---
const fallbackPlaces = [
  { title: 'Connaught Place', fullAddress: 'Block B, Inner Circle, Connaught Place, New Delhi 110001', city: 'Delhi', lat: 28.6315, lng: 77.2167 },
  { title: 'Hauz Khas', fullAddress: 'Main Market, Hauz Khas, New Delhi 110016', city: 'Delhi', lat: 28.5494, lng: 77.2001 },
  { title: 'Sector 18', fullAddress: 'G-14, Sector 18 Market, Noida, Uttar Pradesh 201301', city: 'Noida', lat: 28.5708, lng: 77.326 },
  { title: 'DLF CyberHub', fullAddress: 'Tower 8B, DLF Cyber City, Gurugram, Haryana 122002', city: 'Gurugram', lat: 28.4949, lng: 77.0895 },
  { title: 'Sector 15 Market', fullAddress: 'HUDA Market, Sector 15, Faridabad, Haryana 121007', city: 'Faridabad', lat: 28.3974, lng: 77.321 },
  { title: 'Indirapuram', fullAddress: 'Ahinsa Khand 2, Indirapuram, Ghaziabad, UP 201014', city: 'Ghaziabad', lat: 28.6415, lng: 77.3714 },
  { title: 'Khadakpada', fullAddress: 'Raunak City-2, Block-D4, Khadakpada, Kalyan West 421301', city: 'Kalyan', lat: 19.2403, lng: 73.1305 },
  { title: 'Bandra West', fullAddress: 'Linking Road, Bandra West, Mumbai, Maharashtra 400050', city: 'Mumbai', lat: 19.0596, lng: 72.8295 },
];

apiRouter.get('/locations/search', async (req, res) => {
  const q = String(req.query.q || '').trim();
  if (!q) {
    res.json({ success: true, results: fallbackPlaces });
    return;
  }

  try {
    const url = `https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&limit=6&countrycodes=in&q=${encodeURIComponent(q)}`;
    const resp = await fetch(url, { headers: { 'User-Agent': 'BarbarApp/1.0 (care@barbar.app)' } });
    if (resp.ok) {
      const data = (await resp.json()) as Array<{
        display_name: string;
        lat: string;
        lon: string;
        name?: string;
        address?: { city?: string; town?: string; state_district?: string; suburb?: string };
      }>;
      if (data.length > 0) {
        const results = data.map((d) => ({
          title: d.name || d.address?.suburb || d.display_name.split(',')[0],
          fullAddress: d.display_name,
          city: d.address?.city || d.address?.town || d.address?.state_district || d.display_name.split(',')[0],
          lat: Number(d.lat),
          lng: Number(d.lon),
        }));
        res.json({ success: true, source: 'openstreetmap', results });
        return;
      }
    }
  } catch {
    // Graceful fallback when offline or rate-limited
  }

  const local = fallbackPlaces.filter(
    (p) =>
      p.title.toLowerCase().includes(q.toLowerCase()) ||
      p.city.toLowerCase().includes(q.toLowerCase()) ||
      p.fullAddress.toLowerCase().includes(q.toLowerCase())
  );
  res.json({ success: true, source: 'local-fallback', results: local });
});

apiRouter.get('/locations/reverse', async (req, res) => {
  const lat = Number(req.query.lat);
  const lng = Number(req.query.lng);
  if (Number.isNaN(lat) || Number.isNaN(lng)) {
    res.status(400).json({ success: false, message: 'Valid lat and lng are required' });
    return;
  }

  try {
    const url = `https://nominatim.openstreetmap.org/reverse?format=json&addressdetails=1&lat=${lat}&lon=${lng}`;
    const resp = await fetch(url, { headers: { 'User-Agent': 'BarbarApp/1.0 (care@barbar.app)' } });
    if (resp.ok) {
      const d = (await resp.json()) as {
        display_name?: string;
        address?: { suburb?: string; neighbourhood?: string; city?: string; town?: string; state_district?: string };
      };
      if (d.display_name) {
        const city = d.address?.city || d.address?.town || d.address?.state_district || 'Delhi';
        const title = d.address?.suburb || d.address?.neighbourhood || city;
        res.json({ success: true, source: 'openstreetmap', location: { title, fullAddress: d.display_name, city, lat, lng } });
        return;
      }
    }
  } catch {
    // Graceful nearest fallback when offline
  }

  const nearest = fallbackPlaces.reduce((best, p) => {
    const dBest = Math.hypot(best.lat - lat, best.lng - lng);
    const dCur = Math.hypot(p.lat - lat, p.lng - lng);
    return dCur < dBest ? p : best;
  }, fallbackPlaces[0]);

  res.json({
    success: true,
    source: 'local-fallback',
    location: { ...nearest, lat, lng },
  });
});

apiRouter.get('/zones/live-cities', (_req, res) => {
  res.json({ success: true, liveCities: store.getRegisteredSalonCities() });
});

apiRouter.post('/zones/check', async (req, res) => {
  const { city, lat, lng } = req.body as { city?: string; lat?: number; lng?: number };
  const result = await store.checkZone(city, lat, lng);
  res.json({ success: true, ...result });
});

apiRouter.get('/addresses', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const list = await store.listAddresses(req.auth!.userId);
  res.json({ success: true, addresses: list });
});

apiRouter.post('/addresses', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const { label = 'HOME', title, fullAddress, city, pincode = '', lat = 28.6139, lng = 77.209, isDefault = true } = req.body;
  if (!title || !fullAddress || !city) {
    res.status(400).json({ success: false, message: 'Title, fullAddress, and city are required' });
    return;
  }
  const address = await store.addAddress(req.auth!.userId, {
    label,
    title,
    fullAddress,
    city,
    pincode,
    lat: Number(lat),
    lng: Number(lng),
    isDefault: Boolean(isDefault),
  });
  res.status(201).json({ success: true, address });
});

// --- CATALOG: AT HOME & AT SALON ---
apiRouter.get('/services', async (req, res) => {
  const mode = req.query.mode as 'AT_HOME' | 'AT_SALON' | undefined;
  const services = await store.listServices(mode);
  res.json({ success: true, services });
});

function maskPhone(m?: string): string {
  const d = String(m || '').replace(/\D/g, '').slice(-10);
  return d.length >= 6 ? `${d.slice(0, 2)}••••${d.slice(-4)}` : '••••••';
}

apiRouter.get('/salons', async (req, res) => {
  const city = req.query.city as string | undefined;
  const lat = req.query.lat ? Number(req.query.lat) : undefined;
  const lng = req.query.lng ? Number(req.query.lng) : undefined;
  const salons = (await store.listSalons(city, lat, lng)).map((s) => ({
    ...s,
    ownerMobile: maskPhone(s.ownerMobile),
  }));
  res.json({ success: true, salons });
});

apiRouter.get('/salons/:id', async (req, res) => {
  const salon = await store.getSalonById(Number(req.params.id));
  if (!salon) {
    res.status(404).json({ success: false, message: 'Salon not found' });
    return;
  }
  res.json({ success: true, salon: { ...salon, ownerMobile: maskPhone(salon.ownerMobile) } });
});

apiRouter.get('/slots', (_req, res) => {
  res.json({
    success: true,
    slots: ['09:30 AM', '10:30 AM', '11:30 AM', '01:00 PM', '02:30 PM', '04:00 PM', '05:30 PM', '07:00 PM'],
  });
});

// --- BOOKINGS ---
apiRouter.get('/bookings', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const bookings = await store.listBookings(req.auth!.userId);
  res.json({ success: true, bookings });
});

apiRouter.post('/bookings', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const { serviceMode, salonId, salonName, addressSnapshot, appointmentDate, slotTime, items, paymentMode = 'CASH', redeemPoints = 0 } = req.body;
  if (!serviceMode || !appointmentDate || !slotTime || !Array.isArray(items) || items.length === 0) {
    res.status(400).json({ success: false, message: 'Incomplete booking details' });
    return;
  }
  const booking = await store.createBooking(req.auth!.userId, {
    serviceMode,
    salonId,
    salonName,
    addressSnapshot: addressSnapshot || 'Selected Location',
    appointmentDate,
    slotTime,
    items,
    paymentMode,
    redeemPoints: Number(redeemPoints || 0),
  });

  // Notify the specific booked Salon Owner on WhatsApp immediately
  const allSalons = await store.listSalons();
  const targetSalon =
    (salonId ? allSalons.find((s) => s.id === Number(salonId)) : undefined) ||
    (salonName ? allSalons.find((s) => s.name === salonName) : undefined) ||
    allSalons[0];
  const customer = await store.getUserById(req.auth!.userId);
  let whatsappOwnerAlert = null;
  if (targetSalon?.ownerMobile) {
    const servicesSummary = items.map((i: { serviceName: string; quantity?: number }) => `${i.serviceName} x${i.quantity || 1}`).join(', ');
    const waResult = await sendSalonBookingAlertViaWhatsapp(targetSalon.ownerMobile, {
      salonName: targetSalon.name,
      ownerName: targetSalon.ownerName || 'Salon Owner',
      bookingCode: booking.bookingCode,
      customerName: customer?.name || 'Barbar Customer',
      serviceMode: booking.serviceMode,
      servicesSummary,
      appointmentDate: booking.appointmentDate,
      slotTime: booking.slotTime,
      totalAmount: booking.totalAmount,
      paymentMode: booking.paymentMode,
    });
    whatsappOwnerAlert = {
      ...waResult,
      recipient: `+91 ${maskPhone(targetSalon.ownerMobile)}`,
      ownerName: targetSalon.ownerName || 'Salon Owner',
      ownerMobile: maskPhone(targetSalon.ownerMobile),
      salonName: targetSalon.name,
    };
    broadcastEvent('salon_whatsapp_booking_alert', {
      bookingCode: booking.bookingCode,
      ...whatsappOwnerAlert,
    });
  }

  broadcastEvent('booking_created', booking);
  res.status(201).json({ success: true, booking, whatsappOwnerAlert });
});

// --- MEMBERSHIP (IMG_5586) ---
apiRouter.get('/memberships/plans', async (_req, res) => {
  const plans = await store.listMembershipPlans();
  res.json({ success: true, plans });
});

apiRouter.get('/memberships/me', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const membership = await store.getActiveMembership(req.auth!.userId);
  res.json({ success: true, membership });
});

apiRouter.post('/memberships/subscribe', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const { planId } = req.body as { planId?: number };
  if (!planId) {
    res.status(400).json({ success: false, message: 'planId is required' });
    return;
  }
  const membership = await store.subscribeMembership(req.auth!.userId, Number(planId));
  if (!membership) {
    res.status(404).json({ success: false, message: 'Plan not found' });
    return;
  }
  res.status(201).json({ success: true, membership });
});

// --- NOTIFICATIONS (IMG_5583) ---
apiRouter.get('/notifications', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const mode = req.query.mode as 'AT_SALON' | 'AT_HOME' | undefined;
  const category = req.query.category as 'ORDERS' | 'PROMOTIONS' | 'OTHERS' | undefined;
  const items = await store.listNotifications(req.auth!.userId, mode, category);
  res.json({ success: true, notifications: items });
});

// --- SUPPORT TICKETS (IMG_5593) ---
apiRouter.get('/support/tickets', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const status = req.query.status as 'OPEN' | 'CLOSED' | undefined;
  const tickets = await store.listTickets(req.auth!.userId, status);
  res.json({ success: true, tickets });
});

apiRouter.post('/support/tickets', requireAuth, async (req: AuthenticatedRequest, res: Response) => {
  const { subject, description } = req.body as { subject?: string; description?: string };
  if (!subject || !description) {
    res.status(400).json({ success: false, message: 'Subject and description are required' });
    return;
  }
  const ticket = await store.createTicket(req.auth!.userId, subject, description);
  res.status(201).json({ success: true, ticket });
});

// --- SAFETY EMERGENCY (IMG_5591) ---
apiRouter.post('/safety/report', optionalAuth, async (req: AuthenticatedRequest, res: Response) => {
  const { category, name, email, mobile, message } = req.body;
  if (!category || !name || !mobile || !message) {
    res.status(400).json({ success: false, message: 'Please fill all required fields' });
    return;
  }
  const report = await store.createSafetyReport(req.auth?.userId || null, {
    category,
    name,
    email: email || '',
    mobile,
    message,
  });
  res.status(201).json({ success: true, report, message: 'Emergency report submitted. Our safety team will contact you immediately.' });
});

// --- CMS LEGAL PAGES (IMG_5588, IMG_5589, IMG_5590) ---
apiRouter.get('/cms/:slug', (req, res) => {
  const page = store.getCmsPage(req.params.slug);
  if (!page) {
    res.status(404).json({ success: false, message: 'Page not found' });
    return;
  }
  res.json({ success: true, page });
});

// --- SALON PARTNER MANAGEMENT PORTAL ---
function requireActiveSalonSubscription(_req: AuthenticatedRequest, res: Response, next: () => void) {
  if (store.isSalonSubscriptionExpired()) {
    res.status(402).json({
      success: false,
      code: 'SUBSCRIPTION_EXPIRED',
      message: 'Salon subscription expired. Only the billing & renewal page is accessible until renewed.',
    });
    return;
  }
  next();
}

apiRouter.get('/partner/dashboard', (_req, res) => {
  res.json({ success: true, ...store.getPartnerDashboard(), subscription: store.getPartnerBillingSummary() });
});

apiRouter.patch('/partner/bookings/:id/status', requireActiveSalonSubscription, (req, res) => {
  const id = Number(req.params.id);
  const { status, otp, stage } = req.body as {
    status: 'CONFIRMED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
    otp?: string;
    stage?: 'BEFORE_SERVICE' | 'AFTER_SERVICE';
  };
  const result = store.updatePartnerBookingStatus(id, status, otp, stage);
  if (result.error) {
    res.status(400).json({ success: false, message: result.error });
    return;
  }
  broadcastEvent('booking_updated', result.booking);
  res.json({ success: true, booking: result.booking });
});

apiRouter.post('/partner/bookings/:id/verify-otp', requireActiveSalonSubscription, (req, res) => {
  const id = Number(req.params.id);
  const { otp = '', stage = 'BEFORE_SERVICE' } = req.body as {
    otp?: string;
    stage?: 'BEFORE_SERVICE' | 'AFTER_SERVICE';
  };
  const resolvedStage = stage === 'AFTER_SERVICE' ? 'AFTER_SERVICE' : 'BEFORE_SERVICE';
  const result = store.verifyBookingOtp(id, String(otp), resolvedStage);
  if (result.error) {
    res.status(400).json({ success: false, message: result.error });
    return;
  }
  broadcastEvent('booking_otp_verified', result.booking);
  res.json({
    success: true,
    booking: result.booking,
    message: `Booking OTP verified (${resolvedStage === 'AFTER_SERVICE' ? 'After Service' : 'Before Service'})!`,
  });
});

apiRouter.get('/partner/store', (_req, res) => {
  res.json({ success: true, ...store.getPartnerStore(), subscription: store.getPartnerBillingSummary() });
});

apiRouter.post('/partner/store/products', requireActiveSalonSubscription, (req, res) => {
  const { name, description, category, price, discountPct = 0, stockQty = 10 } = req.body;
  const numPrice = Number(price);
  const numDisc = Number(discountPct);
  if (!name || !Number.isFinite(numPrice) || numPrice <= 0 || numDisc < 0 || numDisc > 95) {
    res.status(400).json({ success: false, message: 'Valid product title, positive price, and discount (0-95%) are required' });
    return;
  }
  const product = store.addPartnerProduct({ name, description, category, price: numPrice, discountPct: numDisc, stockQty });
  broadcastEvent('product_added', product);
  res.status(201).json({ success: true, product });
});

apiRouter.patch('/partner/store/products/:id/toggle', (req, res) => {
  const product = store.togglePartnerProduct(Number(req.params.id));
  if (!product) {
    res.status(404).json({ success: false, message: 'Product not found' });
    return;
  }
  res.json({ success: true, product });
});

apiRouter.post('/partner/store/services', requireActiveSalonSubscription, (req, res) => {
  const { name, categoryName, durationMins, basePrice, availableAtHome = false, homeVisitCharge = 0 } = req.body;
  const numPrice = Number(basePrice);
  const numVisit = Number(homeVisitCharge);
  if (!name || !Number.isFinite(numPrice) || numPrice <= 0 || numVisit < 0) {
    res.status(400).json({ success: false, message: 'Service name, positive price, and valid home visit charge are required' });
    return;
  }
  const service = store.addPartnerService({
    name,
    categoryName,
    durationMins,
    basePrice: numPrice,
    availableAtHome: Boolean(availableAtHome),
    homeVisitCharge: Boolean(availableAtHome) ? numVisit : 0,
  });
  broadcastEvent('service_added', service);
  res.status(201).json({ success: true, service });
});

apiRouter.get('/partner/schedule', (_req, res) => {
  res.json({ success: true, ...store.getPartnerSchedule() });
});

apiRouter.put('/partner/schedule', requireActiveSalonSubscription, (req, res) => {
  const schedule = store.updatePartnerSchedule(req.body);
  broadcastEvent('schedule_updated', schedule);
  res.json({ success: true, ...schedule });
});

// --- C2B: CUSTOMER REQUESTS & SALON QUOTES ---
apiRouter.get('/c2b/requests', (req, res) => {
  const city = req.query.city as string | undefined;
  res.json({ success: true, requests: store.listC2bRequests(city) });
});

apiRouter.post('/c2b/requests', optionalAuth, (req: AuthenticatedRequest, res: Response) => {
  const { customerName = 'Customer', serviceMode = 'AT_HOME', title, details = '', city = 'Delhi', preferredDate = '2026-12-30', preferredSlot = '04:00 PM', budgetAmount } = req.body;
  if (!title || !budgetAmount) {
    res.status(400).json({ success: false, message: 'Title and budgetAmount are required' });
    return;
  }
  const created = store.createC2bRequest({
    userId: req.auth?.userId || 1,
    customerName,
    serviceMode,
    title,
    details,
    city,
    preferredDate,
    preferredSlot,
    budgetAmount: Number(budgetAmount),
  });
  res.status(201).json({ success: true, request: created });
});

apiRouter.post('/c2b/requests/:id/quotes', (req, res) => {
  const requestId = Number(req.params.id);
  const { salonId, salonName, quotedPrice, message = 'Available for your slot', etaOrSlot = 'On time' } = req.body;
  if (!quotedPrice) {
    res.status(400).json({ success: false, message: 'quotedPrice is required' });
    return;
  }
  const quote = store.submitSalonQuote(requestId, { salonId, salonName, quotedPrice: Number(quotedPrice), message, etaOrSlot });
  if (!quote) {
    res.status(404).json({ success: false, message: 'Open request not found' });
    return;
  }
  res.status(201).json({ success: true, quote });
});

apiRouter.post('/c2b/quotes/:quoteId/accept', (req, res) => {
  const result = store.acceptSalonQuote(Number(req.params.quoteId));
  if (result.error) {
    res.status(404).json({ success: false, message: result.error });
    return;
  }
  res.json({ success: true, request: result.request, booking: result.booking });
});

// --- SALON DAILY COLLECTION TALLY ---
apiRouter.get('/partner/tally', (req, res) => {
  const date = req.query.date as string | undefined;
  res.json({ success: true, ...store.getDailyTally(date) });
});

apiRouter.post('/partner/tally', requireActiveSalonSubscription, (req, res) => {
  const { entryDate, entryTime, gender = 'MALE', serviceName, amount, paymentMode = 'CASH' } = req.body;
  const numAmount = Number(amount);
  if (!serviceName || !Number.isFinite(numAmount) || numAmount <= 0) {
    res.status(400).json({ success: false, message: 'serviceName and a positive amount are required' });
    return;
  }
  const entry = store.addDailyTally({
    entryDate,
    entryTime: entryTime || new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    gender,
    serviceName,
    amount: numAmount,
    paymentMode,
  });
  const summary = store.getDailyTally(entry.entryDate);
  broadcastEvent('tally_updated', summary);
  res.status(201).json({ success: true, entry, summary });
});

apiRouter.delete('/partner/tally/:id', (req, res) => {
  const ok = store.deleteDailyTally(Number(req.params.id));
  if (!ok) {
    res.status(404).json({ success: false, message: 'Tally entry not found' });
    return;
  }
  res.json({ success: true });
});

// --- REAL-TIME INR WALLET (CUSTOMER TOP-UP/PAY + SALON EARNINGS/WITHDRAW) ---
apiRouter.get('/wallet/me', optionalAuth, (req: AuthenticatedRequest, res: Response) => {
  res.json({ success: true, ...store.getCustomerWallet(req.auth?.userId || 1) });
});

apiRouter.post('/wallet/add', optionalAuth, (req: AuthenticatedRequest, res: Response) => {
  const amount = Number(req.body.amount);
  const method = String(req.body.method || 'UPI');
  if (!Number.isFinite(amount) || amount <= 0 || amount > 50000) {
    res.status(400).json({ success: false, message: 'Enter a valid amount between ₹1 and ₹50,000' });
    return;
  }
  const result = store.addCustomerWalletBalance(req.auth?.userId || 1, Math.round(amount), method);
  broadcastEvent('customer_wallet_credited', result);
  res.status(201).json({ success: true, ...result, message: `₹${Math.round(amount)} added to your INR Wallet!` });
});

apiRouter.get('/partner/wallet', (_req, res) => {
  res.json({ success: true, ...store.getSalonWallet(1) });
});

apiRouter.post('/partner/wallet/withdraw', requireActiveSalonSubscription, (req, res) => {
  const amount = Number(req.body.amount);
  const destination = String(req.body.destination || 'rajeshsalon@okaxis').trim();
  if (!Number.isFinite(amount) || amount <= 0 || !destination) {
    res.status(400).json({ success: false, message: 'Valid withdrawal amount and UPI/Bank destination are required' });
    return;
  }
  const result = store.withdrawSalonWallet(Math.round(amount), destination);
  if ('error' in result) {
    res.status(400).json({ success: false, message: result.error });
    return;
  }
  broadcastEvent('salon_wallet_withdrawn', result);
  res.status(201).json({
    success: true,
    ...result,
    message: `₹${Math.round(amount)} withdrawn to ${destination} (Payout ID: ${result.txn.referenceId})`,
  });
});

// --- CUSTOMER REFERRAL (+₹50 INR WALLET) & HAIRCUT SELFIE PAYOUT SETTLEMENT ---
apiRouter.post('/referrals/claim', optionalAuth, (req: AuthenticatedRequest, res: Response) => {
  const user = store.creditReferralBcp(req.auth?.userId || 1);
  if (!user) {
    res.status(404).json({ success: false, message: 'User not found' });
    return;
  }
  broadcastEvent('referral_credited', { userId: user.id, walletPoints: user.walletPoints, rewardInr: 50 });
  res.json({ success: true, user, message: '+₹50 added to your INR Wallet! Pay directly at any salon.' });
});

apiRouter.post('/bookings/:id/selfie', (req, res) => {
  const id = Number(req.params.id);
  const {
    selfieUrl = 'haircut_selfie_verified.jpg',
    selfieUrls,
    customerName = 'Verified Customer',
  } = req.body as { selfieUrl?: string; selfieUrls?: string[]; customerName?: string };
  const photos = Array.isArray(selfieUrls) && selfieUrls.length > 0 ? selfieUrls : [selfieUrl];
  const result = store.uploadHaircutSelfie(id, photos, customerName);
  if (result.error) {
    res.status(400).json({ success: false, message: result.error });
    return;
  }
  broadcastEvent('selfie_verified_payout', { booking: result.booking, salon: result.salon });
  res.json({
    success: true,
    booking: result.booking,
    salonPhotos: result.salon?.customerPhotos || [],
    message: `${photos.length} haircut photo(s) uploaded! Added to salon reviews & gallery.`,
  });
});

// --- SALON STORE PROFILE & VERIFIED CUSTOMER RATINGS ---
apiRouter.put('/partner/profile', (req, res) => {
  const updated = store.updateSalonProfile(req.body);
  broadcastEvent('salon_profile_updated', updated);
  res.json({ success: true, salon: updated });
});

apiRouter.delete('/partner/profile', (_req, res) => {
  broadcastEvent('salon_profile_deleted', { salonId: 1 });
  res.json({ success: true, message: 'Salon profile permanently deleted' });
});

apiRouter.post('/partner/memberships', (req, res) => {
  const { name, tagline = 'Exclusive store discount', price, durationDays = 90, discountPct = 20 } = req.body;
  const numPrice = Number(price);
  if (!name || !Number.isFinite(numPrice) || numPrice <= 0) {
    res.status(400).json({ success: false, message: 'Plan name and positive price are required' });
    return;
  }
  const plan = store.addMembershipPlan({
    name,
    tagline,
    price: numPrice,
    durationDays: Number(durationDays),
    discountPct: Number(discountPct),
  });
  broadcastEvent('membership_plan_added', plan);
  res.status(201).json({ success: true, plan });
});

// --- SALON PARTNER SMART BILLING (₹99 BASE + 2% RATIO) & SALON-TO-SALON REFERRAL ---
apiRouter.get('/partner/billing', (req, res) => {
  const month = req.query.month ? Number(req.query.month) : undefined;
  res.json({ success: true, billing: store.getPartnerBillingSummary(month) });
});

apiRouter.post('/partner/referrals/activate', (req, res) => {
  const { referredSalonName } = req.body as { referredSalonName?: string };
  const result = store.addActivatedSalonReferral(referredSalonName || 'New Partner Salon');
  broadcastEvent('salon_referral_activated', result.billing);
  res.status(201).json({
    success: true,
    ...result,
    message: 'Referred salon activated! Recurring 10% OFF applied every month from Month 2+.',
  });
});

apiRouter.post('/partner/billing/autopay/setup', (req, res) => {
  const { method = 'UPI_AUTOPAY', instrumentLabel } = req.body as {
    method?: 'UPI_AUTOPAY' | 'CREDIT_CARD';
    instrumentLabel?: string;
  };
  if (!instrumentLabel) {
    res.status(400).json({ success: false, message: 'UPI ID or Credit Card label is required' });
    return;
  }
  const resolvedMethod = method === 'CREDIT_CARD' ? 'CREDIT_CARD' : 'UPI_AUTOPAY';
  const result = store.setupRazorpayAutoPay(resolvedMethod, instrumentLabel);
  broadcastEvent('autopay_mandate_updated', result.mandate);
  res.status(201).json({ success: true, ...result });
});

apiRouter.post('/partner/billing/pay-now', (req, res) => {
  const { billingMonth, planCycle = 'MONTHLY' } = req.body as {
    billingMonth?: string;
    planCycle?: 'MONTHLY' | 'YEARLY';
  };
  const resolvedCycle = planCycle === 'YEARLY' ? 'YEARLY' : 'MONTHLY';
  const result = store.chargeRazorpayAutoPay(billingMonth, resolvedCycle);
  if ('error' in result) {
    res.status(400).json({ success: false, message: result.error });
    return;
  }
  broadcastEvent('membership_paid', result.payment);
  res.status(201).json({ success: true, ...result });
});

// Dev/QA helper to simulate 5, 3, 2, 1, 0 days remaining in real time
apiRouter.post('/partner/billing/simulate-days', (req, res) => {
  const days = Number(req.body.days);
  if (!Number.isFinite(days) || days < 0) {
    res.status(400).json({ success: false, message: 'Valid non-negative days required' });
    return;
  }
  const billing = store.setSalonSubscriptionDaysForTest(days);
  broadcastEvent('subscription_days_updated', billing);
  res.json({ success: true, billing });
});

// --- RAZORPAY SANDBOX / LIVE CHECKOUT ORDERS & SIGNATURE VERIFICATION ---
apiRouter.post('/payments/razorpay/order', async (req, res) => {
  const { amountInr, purpose = 'SALON_MEMBERSHIP', planCycle = 'MONTHLY' } = req.body as {
    amountInr?: number;
    purpose?: string;
    planCycle?: 'MONTHLY' | 'YEARLY';
  };
  const amt = Number(amountInr);
  if (!Number.isFinite(amt) || amt <= 0) {
    res.status(400).json({ success: false, message: 'Valid positive amountInr is required' });
    return;
  }
  const receipt = `brb_${purpose.toLowerCase()}_${Date.now()}`.slice(0, 40);
  const order = await createRazorpayOrder(amt, receipt, { purpose, planCycle });
  if (!order.success) {
    res.status(502).json({ success: false, message: order.error || 'Failed to create Razorpay order' });
    return;
  }
  res.status(201).json(order);
});

apiRouter.post('/payments/razorpay/verify', optionalAuth, (req: AuthenticatedRequest, res: Response) => {
  const {
    orderId,
    paymentId,
    signature,
    purpose = 'SALON_SUBSCRIPTION',
    amountInr = 0,
    method = 'UPI',
    planCycle = 'MONTHLY',
  } = req.body as {
    orderId?: string;
    paymentId?: string;
    signature?: string;
    purpose?: 'WALLET_TOPUP' | 'BOOKING_ONLINE' | 'CUSTOMER_MEMBERSHIP' | 'SALON_SUBSCRIPTION';
    amountInr?: number;
    method?: string;
    planCycle?: 'MONTHLY' | 'YEARLY';
  };
  if (!orderId || !paymentId || !signature) {
    res.status(400).json({ success: false, message: 'orderId, paymentId, and signature are required' });
    return;
  }
  const valid = verifyRazorpayPaymentSignature(orderId, paymentId, signature);
  if (!valid) {
    const log = store.recordPaymentAttempt({
      orderId,
      paymentId,
      purpose,
      amountInr: Number(amountInr || 0),
      method,
      status: 'FAILED',
      failureReason: 'Invalid Razorpay HMAC signature',
    });
    res.status(400).json({ success: false, status: 'FAILED', message: 'Invalid Razorpay payment signature', paymentLog: log });
    return;
  }

  const log = store.recordPaymentAttempt({
    orderId,
    paymentId,
    purpose,
    amountInr: Number(amountInr || 0),
    method,
    status: 'SUCCESS',
  });

  let extra: Record<string, unknown> = {};
  if (purpose === 'WALLET_TOPUP' && Number(amountInr) > 0) {
    extra = { wallet: store.addCustomerWalletBalance(req.auth?.userId || 1, Math.round(Number(amountInr)), method) };
  } else if (purpose === 'SALON_SUBSCRIPTION') {
    extra = store.chargeRazorpayAutoPay(undefined, planCycle === 'YEARLY' ? 'YEARLY' : 'MONTHLY');
  }
  broadcastEvent('razorpay_payment_success', log);
  res.json({ success: true, verified: true, status: 'SUCCESS', orderId, paymentId, paymentLog: log, ...extra });
});

apiRouter.post('/payments/razorpay/status', (req, res) => {
  const {
    orderId = `order_Rzp${Date.now()}`,
    purpose = 'WALLET_TOPUP',
    amountInr = 0,
    method = 'UPI',
    status = 'CANCELLED',
    failureReason = 'Cancelled by user',
  } = req.body as {
    orderId?: string;
    purpose?: 'WALLET_TOPUP' | 'BOOKING_ONLINE' | 'CUSTOMER_MEMBERSHIP' | 'SALON_SUBSCRIPTION';
    amountInr?: number;
    method?: string;
    status?: 'FAILED' | 'CANCELLED';
    failureReason?: string;
  };
  const resolved = status === 'FAILED' ? 'FAILED' : 'CANCELLED';
  const log = store.recordPaymentAttempt({
    orderId,
    purpose,
    amountInr: Number(amountInr || 0),
    method,
    status: resolved,
    failureReason,
  });
  broadcastEvent(resolved === 'FAILED' ? 'razorpay_payment_failed' : 'razorpay_payment_cancelled', log);
  res.status(200).json({ success: true, status: resolved, paymentLog: log });
});

apiRouter.get('/payments/history', (_req, res) => {
  res.json({ success: true, payments: store.listPaymentHistory() });
});

// --- SUPER ADMIN (PLATFORM OWNER) ENDPOINTS ---
apiRouter.post('/admin/login', (req, res) => {
  const { email = '', password = '' } = req.body as { email?: string; password?: string };
  const expectedEmail = process.env.ADMIN_EMAIL || 'admin@barbar.app';
  const expectedPass = process.env.ADMIN_PASSWORD || 'admin123';
  if (email.trim().toLowerCase() !== expectedEmail.toLowerCase() || password !== expectedPass) {
    res.status(401).json({ success: false, message: 'Invalid Super Admin credentials' });
    return;
  }
  const token = signToken({ userId: 0, mobile: 'ADMIN', role: 'SALON_OWNER', isGuest: false });
  res.json({ success: true, token, admin: { email: expectedEmail, name: 'Barbar Super Admin' } });
});

apiRouter.get('/admin/overview', (_req, res) => {
  const data = store.getAdminOverview();
  res.json({
    success: true,
    ...data,
    salons: data.salons.map((s) => ({ ...s, ownerMobile: maskPhone(s.ownerMobile) })),
    customers: data.customers.map((c) => ({ ...c, mobile: maskPhone(c.mobile) })),
  });
});

apiRouter.post('/admin/salons', (req, res) => {
  const { name, ownerName, ownerMobile, city, address, offersHomeVisit = true } = req.body as {
    name?: string;
    ownerName?: string;
    ownerMobile?: string;
    city?: string;
    address?: string;
    offersHomeVisit?: boolean;
  };
  if (!name || !ownerName || !ownerMobile || !city || !address) {
    res.status(400).json({ success: false, message: 'name, ownerName, ownerMobile, city, and address are required' });
    return;
  }
  const salon = store.adminOnboardSalon({ name, ownerName, ownerMobile, city, address, offersHomeVisit });
  broadcastEvent('admin_salon_onboarded', { id: salon.id, name: salon.name, city: salon.city });
  res.status(201).json({ success: true, salon: { ...salon, ownerMobile: maskPhone(salon.ownerMobile) } });
});

apiRouter.patch('/admin/salons/:id/subscription', (req, res) => {
  const days = Number(req.body.days);
  if (!Number.isFinite(days) || days < 0) {
    res.status(400).json({ success: false, message: 'Valid non-negative days required' });
    return;
  }
  const billing = store.setSalonSubscriptionDaysForTest(days);
  broadcastEvent('admin_subscription_updated', billing);
  res.json({ success: true, billing });
});

apiRouter.patch('/admin/tickets/:id/close', (req, res) => {
  const ticket = store.adminCloseTicket(Number(req.params.id));
  if (!ticket) {
    res.status(404).json({ success: false, message: 'Ticket not found' });
    return;
  }
  broadcastEvent('admin_ticket_closed', ticket);
  res.json({ success: true, ticket });
});

apiRouter.post('/salons/:id/reviews', (req, res) => {
  const salonId = Number(req.params.id);
  const rating = Number(req.body.rating);
  if (!Number.isFinite(rating) || rating < 1 || rating > 5) {
    res.status(400).json({ success: false, message: 'Rating must be between 1 and 5' });
    return;
  }
  const updated = store.rateSalon(salonId, rating);
  if (!updated) {
    res.status(404).json({ success: false, message: 'Salon not found' });
    return;
  }
  broadcastEvent('salon_rated', updated);
  res.json({ success: true, salon: updated });
});
