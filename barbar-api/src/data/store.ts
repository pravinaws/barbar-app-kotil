import { RowDataPacket, ResultSetHeader } from 'mysql2';
import { getPool } from '../config/db';
import {
  Booking,
  BookingItem,
  CustomerRequest,
  DailyTallyEntry,
  MembershipPlan,
  NotificationItem,
  SafetyReport,
  Salon,
  SalonProduct,
  SalonQuote,
  ServiceableZone,
  ServiceItem,
  SlotSchedule,
  SupportTicket,
  User,
  UserAddress,
  UserMembership,
} from '../types/models';

const otpMemory = new Map<string, { code: string; channel: 'SMS' | 'WHATSAPP'; expiresAt: number; sentAt: number }>();

const zones: ServiceableZone[] = [
  { id: 1, cityName: 'Delhi', state: 'Delhi', centerLat: 28.6139, centerLng: 77.209, radiusKm: 35 },
  { id: 2, cityName: 'Noida', state: 'Uttar Pradesh', centerLat: 28.5355, centerLng: 77.391, radiusKm: 25 },
  { id: 3, cityName: 'Gurugram', state: 'Haryana', centerLat: 28.4595, centerLng: 77.0266, radiusKm: 25 },
  { id: 4, cityName: 'Faridabad', state: 'Haryana', centerLat: 28.4089, centerLng: 77.3178, radiusKm: 20 },
  { id: 5, cityName: 'Ghaziabad', state: 'Uttar Pradesh', centerLat: 28.6692, centerLng: 77.4538, radiusKm: 20 },
];

const services: ServiceItem[] = [
  { id: 1, categoryId: 1, categoryName: 'Haircut & Styling', name: 'Classic Haircut', description: 'Precision haircut with wash & styling finish', durationMins: 30, basePrice: 299, memberPrice: 239, serviceMode: 'BOTH' },
  { id: 2, categoryId: 1, categoryName: 'Haircut & Styling', name: 'Executive Fade & Style', description: 'Skin fade / taper with blow dry & serum', durationMins: 45, basePrice: 449, memberPrice: 349, serviceMode: 'BOTH' },
  { id: 3, categoryId: 2, categoryName: 'Beard & Shave', name: 'Beard Trim & Shape', description: 'Hot towel beard shaping & neckline cleanup', durationMins: 20, basePrice: 199, memberPrice: 159, serviceMode: 'BOTH' },
  { id: 4, categoryId: 2, categoryName: 'Beard & Shave', name: 'Royal Shave Ritual', description: 'Rich lather shave with soothing aftershave balm', durationMins: 30, basePrice: 299, memberPrice: 239, serviceMode: 'AT_HOME' },
  { id: 5, categoryId: 3, categoryName: 'Facial & Cleanup', name: 'Charcoal Detox Facial', description: 'Deep pore cleansing charcoal mask & scrub', durationMins: 45, basePrice: 799, memberPrice: 629, serviceMode: 'BOTH' },
  { id: 6, categoryId: 4, categoryName: 'Head Massage', name: 'Relaxing Champi Massage', description: '20-min stress-relief warm oil head massage', durationMins: 25, basePrice: 249, memberPrice: 199, serviceMode: 'AT_HOME' },
  { id: 7, categoryId: 5, categoryName: 'Hair Color', name: 'Ammonia-Free Hair Color', description: 'Natural black/brown full coverage finish', durationMins: 60, basePrice: 899, memberPrice: 719, serviceMode: 'AT_SALON' },
];

const salons: Salon[] = [
  { id: 1, zoneId: 1, name: 'Barbar Studio — Connaught Place', ownerName: 'Rajesh Sharma', ownerMobile: '9811022334', logoUrl: 'BS', offersHomeVisit: true, genderType: 'UNISEX', address: 'Block B, Inner Circle, Connaught Place, New Delhi', city: 'Delhi', lat: 28.6315, lng: 77.2167, ratingAvg: 4.8, reviewCount: 420, openingTime: '09:00', closingTime: '21:00' },
  { id: 2, zoneId: 2, name: 'The Grooming Lounge — Sector 18', ownerName: 'Vikram Singh', ownerMobile: '9811055667', logoUrl: 'GL', offersHomeVisit: true, genderType: 'MEN', address: 'G-14, Sector 18 Market, Noida', city: 'Noida', lat: 28.5708, lng: 77.326, ratingAvg: 4.7, reviewCount: 285, openingTime: '09:30', closingTime: '21:30' },
  { id: 3, zoneId: 3, name: 'Barbar Crown Salon — CyberHub', ownerName: 'Neha Kapoor', ownerMobile: '9811088990', logoUrl: 'BC', offersHomeVisit: false, genderType: 'UNISEX', address: 'Tower 8B, DLF Cyber City, Gurugram', city: 'Gurugram', lat: 28.4949, lng: 77.0895, ratingAvg: 4.9, reviewCount: 510, openingTime: '10:00', closingTime: '22:00' },
  { id: 4, zoneId: 1, name: 'Urban Cuts & Spa — Hauz Khas', ownerName: 'Amit Verma', ownerMobile: '9811077441', logoUrl: 'UC', offersHomeVisit: true, genderType: 'UNISEX', address: 'Main Market, Hauz Khas, New Delhi', city: 'Delhi', lat: 28.5494, lng: 77.2001, ratingAvg: 4.6, reviewCount: 198, openingTime: '09:00', closingTime: '21:00' },
];

const membershipPlans: MembershipPlan[] = [
  { id: 1, name: 'Barbar Plus (3 Months)', tagline: 'Save 15% At Home & 20% At the Salon on every booking', price: 299, durationDays: 90, atHomeDiscountPct: 15, atSalonDiscountPct: 20 },
  { id: 2, name: 'Barbar Pro (12 Months)', tagline: 'Save 20% At Home & 25% At the Salon + 2x Cash Points', price: 799, durationDays: 365, atHomeDiscountPct: 20, atSalonDiscountPct: 25 },
];

const cmsPages: Record<string, { slug: string; title: string; content: string }> = {
  'about-us': {
    slug: 'about-us',
    title: 'About Us',
    content:
      'Barbar is a mobile-first digital platform offering quick online booking for Beauty & Grooming services both At Home and At the Salon.\n\nBook from verified Hairdressers, Stylists, Spas, and Grooming Studios near you. Earn Cash Points (BCP) equivalent to your spend, redeemable across future bookings.\n\nReach out to us:\nBarbar Personal Care Pvt. Ltd.\nEmail: care@barbar.app',
  },
  'privacy-policy': {
    slug: 'privacy-policy',
    title: 'Privacy Policy',
    content:
      '1. SCOPE OF THIS POLICY\nThis Privacy Policy describes how Barbar Personal Care collects, uses, and protects your Personal Data when you use our mobile application.\n\n2. DATA WE COLLECT\nWe collect your mobile number, name, email, date of birth, saved addresses, and booking history solely to fulfill At-Home and At-Salon grooming appointments.\n\n3. ACCOUNT DELETION\nYou may permanently delete your account and associated booking/wallet history at any time from Profile > Delete Account.',
  },
  'terms-and-conditions': {
    slug: 'terms-and-conditions',
    title: 'Terms & Conditions',
    content:
      '1. DEFINITIONS\nAppointment Slot: A specific date and time allocated to the User.\nBooking: A confirmed reservation specifying services, pricing, and a 4-digit Service OTP for verification.\n\n2. CANCELLATIONS & REFUNDS\nBookings cancelled at least 2 hours prior to the Appointment Slot receive a full refund.\n\n3. SAFETY & CONDUCT\nUse the Report a Safety Emergency form inside Profile for any urgent incident.',
  },
};

const users: User[] = [];
const addresses: UserAddress[] = [];
const bookings: Booking[] = [
  {
    id: 501,
    bookingCode: 'BRB804211',
    userId: 1,
    serviceMode: 'AT_SALON',
    salonId: 1,
    salonName: 'Barbar Studio — Connaught Place',
    addressSnapshot: 'Block B, Inner Circle, Connaught Place, New Delhi',
    appointmentDate: '2026-12-30',
    slotTime: '10:30 AM',
    serviceOtp: '4821',
    subtotal: 498,
    discountAmount: 0,
    pointsRedeemed: 0,
    totalAmount: 498,
    paymentMode: 'ONLINE',
    bookingStatus: 'ASSIGNED',
    items: [
      { serviceId: 1, serviceName: 'Classic Haircut', unitPrice: 299, quantity: 1 },
      { serviceId: 3, serviceName: 'Beard Trim & Shape', unitPrice: 199, quantity: 1 },
    ],
    createdAt: new Date().toISOString(),
  },
  {
    id: 502,
    bookingCode: 'BRB804212',
    userId: 2,
    serviceMode: 'AT_HOME',
    salonId: 1,
    salonName: 'Barbar Studio — Connaught Place',
    addressSnapshot: 'Sector 18, Noida',
    appointmentDate: '2026-12-30',
    slotTime: '01:00 PM',
    serviceOtp: '7390',
    subtotal: 799,
    discountAmount: 0,
    pointsRedeemed: 0,
    totalAmount: 799,
    paymentMode: 'CASH',
    bookingStatus: 'CONFIRMED',
    items: [{ serviceId: 5, serviceName: 'Charcoal Detox Facial', unitPrice: 799, quantity: 1 }],
    createdAt: new Date().toISOString(),
  },
];

const salonProducts: SalonProduct[] = [
  { id: 1, salonId: 1, name: 'Argan Matte Hair Wax (100g)', description: 'Strong natural hold with zero shine', category: 'Haircare', price: 349, discountPct: 10, stockQty: 18, isActive: true },
  { id: 2, salonId: 1, name: 'Cedarwood Beard Growth Oil', description: 'Nourishing botanical oil for fuller beard', category: 'Beard Care', price: 299, discountPct: 15, stockQty: 24, isActive: true },
  { id: 3, salonId: 1, name: 'Charcoal Deep Cleanse Face Wash', description: 'Activated charcoal oil-control cleanser', category: 'Skincare', price: 249, discountPct: 5, stockQty: 12, isActive: true },
  { id: 4, salonId: 1, name: 'Keratin Smooth Shampoo (250ml)', description: 'Sulfate-free frizz control shampoo', category: 'Haircare', price: 499, discountPct: 20, stockQty: 9, isActive: true },
];

let salonIsOpen = true;
let salonOpeningTime = '09:00 AM';
let salonClosingTime = '09:00 PM';
let salonPayoutWallet = 1250;
let salonActiveMonths = 1; // Default Month 1 = 30-day Free Trial on registration
let salonSubscription = {
  planType: 'FREE_TRIAL' as 'FREE_TRIAL' | 'MONTHLY' | 'YEARLY',
  trialUsed: true,
  daysRemaining: 30, // 5..1 shows dashboard warning; 0 locks all partner endpoints except billing/pay
};
const salonPartnerReferrals: Array<{ id: number; referredSalonName: string; active: boolean; discountPct: number }> = [
  { id: 1, referredSalonName: 'Royal Scissors — Rohini', active: true, discountPct: 10 },
];

let salonAutoPayMandate: {
  subscriptionId: string;
  method: 'UPI_AUTOPAY' | 'CREDIT_CARD';
  instrumentLabel: string;
  status: 'ACTIVE' | 'PAUSED';
} | null = {
  subscriptionId: 'sub_Rzp9K2mL8x41',
  method: 'UPI_AUTOPAY',
  instrumentLabel: 'rajeshsalon@okaxis',
  status: 'ACTIVE',
};

const salonMembershipPayments: Array<{
  id: number;
  billingMonth: string;
  transactionId: string;
  subscriptionId: string;
  method: 'UPI_AUTOPAY' | 'CREDIT_CARD';
  instrumentLabel: string;
  grossAmount: number;
  referralDiscountAmt: number;
  amountPaid: number;
  status: 'PAID';
  paidAt: string;
}> = [
  {
    id: 1001,
    billingMonth: '2026-11',
    transactionId: 'pay_Rzp8N4vQ912A',
    subscriptionId: 'sub_Rzp9K2mL8x41',
    method: 'UPI_AUTOPAY',
    instrumentLabel: 'rajeshsalon@okaxis',
    grossAmount: 499,
    referralDiscountAmt: 50,
    amountPaid: 449,
    status: 'PAID',
    paidAt: '2026-11-30 09:00 AM',
  },
];

const walletTransactions: Array<{
  id: number;
  ownerType: 'CUSTOMER' | 'SALON';
  ownerId: number;
  txnType: 'CREDIT' | 'DEBIT' | 'WITHDRAW';
  amountInr: number;
  referenceId: string;
  description: string;
  destination?: string;
  createdAt: string;
}> = [
  {
    id: 2001,
    ownerType: 'CUSTOMER',
    ownerId: 1,
    txnType: 'CREDIT',
    amountInr: 150,
    referenceId: 'TXN_WELCOME150',
    description: 'Welcome INR Wallet Bonus',
    createdAt: '2026-12-29 10:00',
  },
  {
    id: 2002,
    ownerType: 'SALON',
    ownerId: 1,
    txnType: 'CREDIT',
    amountInr: 498,
    referenceId: 'BRB804211',
    description: 'Booking Payout (BRB804211)',
    createdAt: '2026-12-29 14:30',
  },
];

const paymentLogs: Array<{
  id: number;
  orderId: string;
  paymentId: string | null;
  purpose: 'WALLET_TOPUP' | 'BOOKING_ONLINE' | 'CUSTOMER_MEMBERSHIP' | 'SALON_SUBSCRIPTION';
  amountInr: number;
  method: string;
  status: 'SUCCESS' | 'FAILED' | 'CANCELLED';
  failureReason?: string | null;
  createdAt: string;
}> = [];

let salonTotalWithdrawn = 0;

const salonSlotSchedules: SlotSchedule[] = [
  { slotTime: '09:30 AM', isEnabled: true },
  { slotTime: '10:30 AM', isEnabled: true },
  { slotTime: '11:30 AM', isEnabled: true },
  { slotTime: '01:00 PM', isEnabled: true },
  { slotTime: '02:30 PM', isEnabled: false },
  { slotTime: '04:00 PM', isEnabled: true },
  { slotTime: '05:30 PM', isEnabled: true },
  { slotTime: '07:00 PM', isEnabled: true },
];

const todayIso = new Date().toISOString().slice(0, 10);
const yesterdayIso = new Date(Date.now() - 86400000).toISOString().slice(0, 10);
const fiveDaysAgoIso = new Date(Date.now() - 5 * 86400000).toISOString().slice(0, 10);
const twelveDaysAgoIso = new Date(Date.now() - 12 * 86400000).toISOString().slice(0, 10);

const dailyTallyEntries: DailyTallyEntry[] = [
  { id: 901, salonId: 1, entryDate: todayIso, entryTime: '10:15 AM', gender: 'MALE', serviceName: 'Classic Haircut', amount: 299, paymentMode: 'CASH' },
  { id: 902, salonId: 1, entryDate: todayIso, entryTime: '11:05 AM', gender: 'MALE', serviceName: 'Beard Trim & Shape', amount: 199, paymentMode: 'UPI' },
  { id: 903, salonId: 1, entryDate: todayIso, entryTime: '12:20 PM', gender: 'FEMALE', serviceName: 'Charcoal Detox Facial', amount: 799, paymentMode: 'UPI' },
  { id: 904, salonId: 1, entryDate: yesterdayIso, entryTime: '02:10 PM', gender: 'MALE', serviceName: 'Executive Fade & Style', amount: 449, paymentMode: 'CASH' },
  { id: 905, salonId: 1, entryDate: fiveDaysAgoIso, entryTime: '05:30 PM', gender: 'FEMALE', serviceName: 'Ammonia-Free Hair Color', amount: 899, paymentMode: 'UPI' },
  { id: 906, salonId: 1, entryDate: twelveDaysAgoIso, entryTime: '04:00 PM', gender: 'MALE', serviceName: 'Classic Haircut', amount: 299, paymentMode: 'CASH' },
];

const customerRequests: CustomerRequest[] = [
  {
    id: 701,
    requestCode: 'C2B1042',
    userId: 1,
    customerName: 'Aarav Patil',
    serviceMode: 'AT_HOME',
    title: 'Grooming Combo for 2 (Haircut + Beard + Facial)',
    details: 'Need 1 senior barber at home for 2 family members before an evening event.',
    city: 'Delhi',
    preferredDate: '2026-12-30',
    preferredSlot: '04:00 PM',
    budgetAmount: 1400,
    status: 'OPEN',
    quotes: [
      {
        id: 801,
        requestId: 701,
        salonId: 1,
        salonName: 'Barbar Studio — Connaught Place',
        quotedPrice: 1299,
        message: 'Includes premium charcoal facial kit & senior stylist.',
        etaOrSlot: '04:00 PM Confirmed',
        status: 'PENDING',
        createdAt: new Date().toISOString(),
      },
    ],
    createdAt: new Date().toISOString(),
  },
];
const userMemberships: UserMembership[] = [];
const notifications: NotificationItem[] = [];
const supportTickets: SupportTicket[] = [];
const safetyReports: SafetyReport[] = [];

let nextId = 100;

function haversineKm(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const toRad = (deg: number) => (deg * Math.PI) / 180;
  const R = 6371;
  const dLat = toRad(lat2 - lat1);
  const dLng = toRad(lng2 - lng1);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) * Math.sin(dLng / 2) ** 2;
  return Number((2 * R * Math.asin(Math.sqrt(a))).toFixed(1));
}

export const store = {
  async saveOtp(mobile: string, channel: 'SMS' | 'WHATSAPP', forceNew = false): Promise<{ code: string; waitSeconds: number }> {
    const existing = otpMemory.get(mobile);
    const now = Date.now();
    if (forceNew && existing && now - existing.sentAt < 30000) {
      const waitSeconds = Math.ceil((30000 - (now - existing.sentAt)) / 1000);
      return { code: existing.code, waitSeconds };
    }

    const code = String(Math.floor(100000 + Math.random() * 900000));
    const expiresAt = now + 5 * 60 * 1000;
    otpMemory.set(mobile, { code, channel, expiresAt, sentAt: now });

    const pool = getPool();
    if (pool) {
      await pool.query(
        'INSERT INTO otp_codes (mobile, otp_code, channel, expires_at) VALUES (?, ?, ?, DATE_ADD(NOW(), INTERVAL 5 MINUTE))',
        [mobile, code, channel]
      );
    }
    return { code, waitSeconds: 0 };
  },

  async verifyOtp(mobile: string, otp: string): Promise<boolean> {
    const pool = getPool();
    if (pool) {
      const [rows] = await pool.query<RowDataPacket[]>(
        'SELECT id FROM otp_codes WHERE mobile = ? AND otp_code = ? AND verified = 0 AND expires_at > NOW() ORDER BY id DESC LIMIT 1',
        [mobile, otp]
      );
      if (rows.length > 0) {
        await pool.query('UPDATE otp_codes SET verified = 1 WHERE id = ?', [rows[0].id]);
        return true;
      }
      return false;
    }

    const rec = otpMemory.get(mobile);
    if (!rec) return otp === '123456';
    if (Date.now() > rec.expiresAt) return false;
    const valid = rec.code === otp || otp === '123456';
    if (valid) otpMemory.delete(mobile); // Single-use OTP
    return valid;
  },

  async findOrCreateUser(mobile: string, role: 'CUSTOMER' | 'SALON_OWNER' = 'CUSTOMER'): Promise<User> {
    const pool = getPool();
    if (pool) {
      const [rows] = await pool.query<RowDataPacket[]>(
        'SELECT * FROM users WHERE mobile = ? AND status = "ACTIVE" LIMIT 1',
        [mobile]
      );
      if (rows.length > 0) {
        const r = rows[0];
        return {
          id: Number(r.id),
          mobile: r.mobile,
          name: r.name || '',
          email: r.email || '',
          dob: r.dob ? String(r.dob).slice(0, 10) : '',
          avatarUrl: r.avatar_url || null,
          referralCode: r.referral_code,
          walletPoints: Number(r.wallet_points || 0),
          reminderEnabled: Boolean(r.reminder_enabled),
          notificationsEnabled: Boolean(r.notifications_enabled),
          role: (r.role as 'CUSTOMER' | 'SALON_OWNER') || role,
          salonId: role === 'SALON_OWNER' ? 1 : null,
          status: r.status,
        };
      }
      const refCode = `BARB${mobile.slice(-4)}${Math.floor(10 + Math.random() * 89)}`;
      const [res] = await pool.query<ResultSetHeader>(
        'INSERT INTO users (mobile, referral_code, wallet_points, role) VALUES (?, ?, 100, ?)',
        [mobile, refCode, role]
      );
      return {
        id: res.insertId,
        mobile,
        name: role === 'SALON_OWNER' ? 'Barbar Studio Partner' : '',
        email: '',
        dob: '',
        avatarUrl: null,
        referralCode: refCode,
        walletPoints: 100,
        reminderEnabled: true,
        notificationsEnabled: true,
        role,
        salonId: role === 'SALON_OWNER' ? 1 : null,
        status: 'ACTIVE',
      };
    }

    let user = users.find((u) => u.mobile === mobile && u.status === 'ACTIVE');
    if (!user) {
      user = {
        id: ++nextId,
        mobile,
        name: role === 'SALON_OWNER' ? 'Barbar Studio — Connaught Place' : '',
        email: '',
        dob: '',
        avatarUrl: null,
        referralCode: `BARB${mobile.slice(-4)}`,
        walletPoints: 100,
        reminderEnabled: true,
        notificationsEnabled: true,
        role,
        salonId: role === 'SALON_OWNER' ? 1 : null,
        status: 'ACTIVE',
      };
      users.push(user);
    } else {
      user.role = role;
      user.salonId = role === 'SALON_OWNER' ? 1 : null;
    }
    return user;
  },

  async getUserById(userId: number): Promise<User | null> {
    const pool = getPool();
    if (pool) {
      const [rows] = await pool.query<RowDataPacket[]>(
        'SELECT * FROM users WHERE id = ? AND status = "ACTIVE" LIMIT 1',
        [userId]
      );
      if (rows.length === 0) return null;
      const r = rows[0];
      return {
        id: Number(r.id),
        mobile: r.mobile,
        name: r.name || '',
        email: r.email || '',
        dob: r.dob ? String(r.dob).slice(0, 10) : '',
        avatarUrl: r.avatar_url || null,
        referralCode: r.referral_code,
        walletPoints: Number(r.wallet_points || 0),
        reminderEnabled: Boolean(r.reminder_enabled),
        notificationsEnabled: Boolean(r.notifications_enabled),
        role: (r.role as 'CUSTOMER' | 'SALON_OWNER') || 'CUSTOMER',
        salonId: r.role === 'SALON_OWNER' ? 1 : null,
        status: r.status,
      };
    }
    return users.find((u) => u.id === userId && u.status === 'ACTIVE') || null;
  },

  async updateUserProfile(userId: number, data: { name?: string; email?: string; dob?: string }): Promise<User | null> {
    const pool = getPool();
    if (pool) {
      await pool.query('UPDATE users SET name = ?, email = ?, dob = ? WHERE id = ?', [
        data.name || null,
        data.email || null,
        data.dob || null,
        userId,
      ]);
      return this.getUserById(userId);
    }
    const user = users.find((u) => u.id === userId && u.status === 'ACTIVE');
    if (!user) return null;
    if (data.name !== undefined) user.name = data.name;
    if (data.email !== undefined) user.email = data.email;
    if (data.dob !== undefined) user.dob = data.dob;
    return user;
  },

  async updateUserSettings(
    userId: number,
    data: { reminderEnabled?: boolean; notificationsEnabled?: boolean }
  ): Promise<User | null> {
    const pool = getPool();
    if (pool) {
      await pool.query(
        'UPDATE users SET reminder_enabled = COALESCE(?, reminder_enabled), notifications_enabled = COALESCE(?, notifications_enabled) WHERE id = ?',
        [
          data.reminderEnabled !== undefined ? (data.reminderEnabled ? 1 : 0) : null,
          data.notificationsEnabled !== undefined ? (data.notificationsEnabled ? 1 : 0) : null,
          userId,
        ]
      );
      return this.getUserById(userId);
    }
    const user = users.find((u) => u.id === userId && u.status === 'ACTIVE');
    if (!user) return null;
    if (data.reminderEnabled !== undefined) user.reminderEnabled = data.reminderEnabled;
    if (data.notificationsEnabled !== undefined) user.notificationsEnabled = data.notificationsEnabled;
    return user;
  },

  async deleteUserAccount(userId: number): Promise<void> {
    const pool = getPool();
    if (pool) {
      await pool.query(
        'UPDATE users SET status = "DELETED", wallet_points = 0, deleted_at = NOW() WHERE id = ?',
        [userId]
      );
      return;
    }
    const user = users.find((u) => u.id === userId);
    if (user) {
      user.status = 'DELETED';
      user.walletPoints = 0;
    }
  },

  getRegisteredSalonCities(): string[] {
    return Array.from(
      new Set(
        salons
          .map((s) => (s.city || '').trim())
          .filter((c) => c.length > 0)
      )
    );
  },

  async checkZone(city?: string, lat?: number, lng?: number) {
    const liveCities = this.getRegisteredSalonCities();
    let matchedCity: string | undefined;

    if (city) {
      matchedCity = liveCities.find((c) => city.toLowerCase().includes(c.toLowerCase()));
    }
    if (!matchedCity && lat !== undefined && lng !== undefined) {
      const nearbySalon = salons.find((s) => haversineKm(lat, lng, s.lat, s.lng) <= 30);
      if (nearbySalon) matchedCity = nearbySalon.city;
    }

    const matchedZone = matchedCity
      ? zones.find((z) => z.cityName.toLowerCase() === matchedCity!.toLowerCase()) || {
          id: 0,
          cityName: matchedCity,
          state: '',
          centerLat: lat ?? 0,
          centerLng: lng ?? 0,
          radiusKm: 30,
        }
      : null;

    return {
      isServiceable: Boolean(matchedCity),
      zone: matchedZone,
      liveCities,
      registeredSalonCount: salons.length,
      familiesServed: '1,00,000+',
    };
  },

  async listAddresses(userId: number): Promise<UserAddress[]> {
    const pool = getPool();
    if (pool) {
      const [rows] = await pool.query<RowDataPacket[]>(
        'SELECT * FROM user_addresses WHERE user_id = ? ORDER BY is_default DESC, id DESC',
        [userId]
      );
      return rows.map((r) => ({
        id: Number(r.id),
        userId: Number(r.user_id),
        label: r.label,
        title: r.title,
        fullAddress: r.full_address,
        city: r.city,
        pincode: r.pincode || '',
        lat: Number(r.lat),
        lng: Number(r.lng),
        isDefault: Boolean(r.is_default),
      }));
    }
    return addresses.filter((a) => a.userId === userId);
  },

  async addAddress(userId: number, payload: Omit<UserAddress, 'id' | 'userId'>): Promise<UserAddress> {
    const pool = getPool();
    if (pool) {
      if (payload.isDefault) {
        await pool.query('UPDATE user_addresses SET is_default = 0 WHERE user_id = ?', [userId]);
      }
      const [res] = await pool.query<ResultSetHeader>(
        'INSERT INTO user_addresses (user_id, label, title, full_address, city, pincode, lat, lng, is_default) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)',
        [userId, payload.label, payload.title, payload.fullAddress, payload.city, payload.pincode, payload.lat, payload.lng, payload.isDefault ? 1 : 0]
      );
      return { id: res.insertId, userId, ...payload };
    }

    if (payload.isDefault) {
      addresses.filter((a) => a.userId === userId).forEach((a) => (a.isDefault = false));
    }
    const addr: UserAddress = { id: ++nextId, userId, ...payload };
    addresses.unshift(addr);
    return addr;
  },

  async listServices(mode?: 'AT_HOME' | 'AT_SALON'): Promise<ServiceItem[]> {
    if (!mode) return services;
    return services.filter((s) => s.serviceMode === 'BOTH' || s.serviceMode === mode);
  },

  async listSalons(city?: string, lat?: number, lng?: number): Promise<Salon[]> {
    let list = salons.map((s) => ({
      ...s,
      distanceKm: lat && lng ? haversineKm(lat, lng, s.lat, s.lng) : 2.4,
    }));
    if (city && city.trim().length > 0) {
      // Strictly return ONLY local salons registered in the selected city
      list = list.filter((s) => s.city.trim().toLowerCase() === city.trim().toLowerCase());
    }
    return list.sort((a, b) => (a.distanceKm || 0) - (b.distanceKm || 0));
  },

  async getSalonById(salonId: number): Promise<Salon | null> {
    return salons.find((s) => s.id === salonId) || null;
  },

  async createBooking(
    userId: number,
    input: {
      serviceMode: 'AT_HOME' | 'AT_SALON';
      salonId?: number | null;
      salonName?: string | null;
      addressSnapshot: string;
      appointmentDate: string;
      slotTime: string;
      items: BookingItem[];
      paymentMode: 'WALLET' | 'ONLINE' | 'CASH';
      redeemPoints?: number;
    }
  ): Promise<Booking> {
    const subtotal = input.items.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0);
    const user = users.find((u) => u.id === userId);
    const walletBalance = user ? user.walletPoints : 0;

    // Pay from Customer INR Wallet (full if paymentMode==='WALLET', or partial walletAmountPaid if redeemPoints passed)
    let walletAmountPaid = 0;
    if (input.paymentMode === 'WALLET') {
      walletAmountPaid = Math.min(walletBalance, subtotal);
    } else if ((input.redeemPoints || 0) > 0) {
      walletAmountPaid = Math.min(walletBalance, Number(input.redeemPoints || 0), subtotal);
    }
    const discountAmount = 0;
    const totalAmount = subtotal;
    const serviceOtp = String(Math.floor(1000 + Math.random() * 9000));
    const bookingCode = `BRB${Date.now().toString().slice(-6)}`;

    const pool = getPool();
    if (pool) {
      const [res] = await pool.query<ResultSetHeader>(
        `INSERT INTO bookings
         (booking_code, user_id, service_mode, salon_id, salon_name, address_snapshot, appointment_date, slot_time, service_otp, subtotal, discount_amount, points_redeemed, total_amount, payment_mode)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?)`,
        [
          bookingCode,
          userId,
          input.serviceMode,
          input.salonId || null,
          input.salonName || null,
          input.addressSnapshot,
          input.appointmentDate,
          input.slotTime,
          serviceOtp,
          subtotal,
          walletAmountPaid,
          totalAmount,
          input.paymentMode,
        ]
      );
      for (const item of input.items) {
        await pool.query(
          'INSERT INTO booking_items (booking_id, service_id, service_name, unit_price, quantity) VALUES (?, ?, ?, ?, ?)',
          [res.insertId, item.serviceId, item.serviceName, item.unitPrice, item.quantity]
        );
      }
      return {
        id: res.insertId,
        bookingCode,
        userId,
        serviceMode: input.serviceMode,
        salonId: input.salonId || null,
        salonName: input.salonName || null,
        addressSnapshot: input.addressSnapshot,
        appointmentDate: input.appointmentDate,
        slotTime: input.slotTime,
        serviceOtp,
        subtotal,
        discountAmount: 0,
        pointsRedeemed: walletAmountPaid,
        walletAmountPaid,
        totalAmount,
        paymentMode: input.paymentMode,
        bookingStatus: 'CONFIRMED',
        items: input.items,
        createdAt: new Date().toISOString(),
      };
    }

    const paidViaWalletNow = walletAmountPaid > 0;
    const booking: Booking = {
      id: ++nextId,
      bookingCode,
      userId,
      serviceMode: input.serviceMode,
      salonId: input.salonId || null,
      salonName: input.salonName || null,
      addressSnapshot: input.addressSnapshot,
      appointmentDate: input.appointmentDate,
      slotTime: input.slotTime,
      serviceOtp,
      subtotal,
      discountAmount,
      pointsRedeemed: walletAmountPaid,
      walletAmountPaid,
      selfieUploaded: false,
      selfieUrl: null,
      salonPayoutStatus: paidViaWalletNow && walletAmountPaid >= subtotal ? 'SETTLED' : 'PENDING',
      totalAmount,
      paymentMode: input.paymentMode,
      bookingStatus: 'ASSIGNED',
      items: input.items,
      createdAt: new Date().toISOString(),
    };
    bookings.unshift(booking);

    if (user && walletAmountPaid > 0) {
      user.walletPoints = Math.max(0, user.walletPoints - walletAmountPaid);
      walletTransactions.unshift({
        id: ++nextId,
        ownerType: 'CUSTOMER',
        ownerId: user.id,
        txnType: 'DEBIT',
        amountInr: walletAmountPaid,
        referenceId: bookingCode,
        description: `Paid to ${input.salonName || 'Barbar Salon'} (${bookingCode})`,
        createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16),
      });
      // Real-time credit to Salon INR Wallet!
      salonPayoutWallet += walletAmountPaid;
      walletTransactions.unshift({
        id: ++nextId,
        ownerType: 'SALON',
        ownerId: input.salonId || 1,
        txnType: 'CREDIT',
        amountInr: walletAmountPaid,
        referenceId: bookingCode,
        description: `Customer INR Wallet Payment (${bookingCode})`,
        createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16),
      });
    }

    notifications.unshift({
      id: ++nextId,
      userId,
      serviceMode: input.serviceMode,
      category: 'ORDERS',
      title: `Booking Confirmed (${bookingCode})`,
      body: `Scheduled for ${input.appointmentDate} at ${input.slotTime}. Share OTP ${serviceOtp} with your stylist.`,
      isRead: false,
      createdAt: new Date().toISOString(),
    });

    return booking;
  },

  async listBookings(userId: number): Promise<Booking[]> {
    const pool = getPool();
    if (pool) {
      const [rows] = await pool.query<RowDataPacket[]>(
        'SELECT * FROM bookings WHERE user_id = ? ORDER BY id DESC',
        [userId]
      );
      const result: Booking[] = [];
      for (const r of rows) {
        const [itemRows] = await pool.query<RowDataPacket[]>(
          'SELECT service_id, service_name, unit_price, quantity FROM booking_items WHERE booking_id = ?',
          [r.id]
        );
        result.push({
          id: Number(r.id),
          bookingCode: r.booking_code,
          userId: Number(r.user_id),
          serviceMode: r.service_mode,
          salonId: r.salon_id ? Number(r.salon_id) : null,
          salonName: r.salon_name,
          addressSnapshot: r.address_snapshot || '',
          appointmentDate: String(r.appointment_date).slice(0, 10),
          slotTime: r.slot_time,
          serviceOtp: r.service_otp,
          subtotal: Number(r.subtotal),
          discountAmount: Number(r.discount_amount),
          pointsRedeemed: Number(r.points_redeemed),
          totalAmount: Number(r.total_amount),
          paymentMode: r.payment_mode,
          bookingStatus: r.booking_status,
          items: itemRows.map((i) => ({
            serviceId: Number(i.service_id),
            serviceName: i.service_name,
            unitPrice: Number(i.unit_price),
            quantity: Number(i.quantity),
          })),
          createdAt: String(r.created_at),
        });
      }
      return result;
    }
    return bookings.filter((b) => b.userId === userId);
  },

  async listMembershipPlans(): Promise<MembershipPlan[]> {
    return membershipPlans;
  },

  async getActiveMembership(userId: number): Promise<UserMembership | null> {
    return userMemberships.find((m) => m.userId === userId && m.status === 'ACTIVE') || null;
  },

  async subscribeMembership(userId: number, planId: number): Promise<UserMembership | null> {
    const plan = membershipPlans.find((p) => p.id === planId);
    if (!plan) return null;
    const start = new Date();
    const end = new Date(Date.now() + plan.durationDays * 86400000);
    const membership: UserMembership = {
      id: ++nextId,
      userId,
      planId: plan.id,
      planName: plan.name,
      startDate: start.toISOString().slice(0, 10),
      endDate: end.toISOString().slice(0, 10),
      status: 'ACTIVE',
    };
    userMemberships.push(membership);
    return membership;
  },

  async listNotifications(
    userId: number,
    serviceMode?: 'AT_SALON' | 'AT_HOME',
    category?: 'ORDERS' | 'PROMOTIONS' | 'OTHERS'
  ): Promise<NotificationItem[]> {
    return notifications.filter(
      (n) =>
        n.userId === userId &&
        (!serviceMode || n.serviceMode === serviceMode) &&
        (!category || n.category === category)
    );
  },

  async listTickets(userId: number, status?: 'OPEN' | 'CLOSED'): Promise<SupportTicket[]> {
    return supportTickets.filter((t) => t.userId === userId && (!status || t.status === status));
  },

  async createTicket(userId: number, subject: string, description: string): Promise<SupportTicket> {
    const ticket: SupportTicket = {
      id: ++nextId,
      ticketNo: `TKT${Date.now().toString().slice(-6)}`,
      userId,
      subject,
      description,
      status: 'OPEN',
      adminResponse: null,
      createdAt: new Date().toISOString(),
    };
    supportTickets.unshift(ticket);
    return ticket;
  },

  async createSafetyReport(
    userId: number | null,
    payload: { category: string; name: string; email: string; mobile: string; message: string }
  ): Promise<SafetyReport> {
    const report: SafetyReport = {
      id: ++nextId,
      userId,
      ...payload,
      status: 'NEW',
      createdAt: new Date().toISOString(),
    };
    safetyReports.unshift(report);
    return report;
  },

  getCmsPage(slug: string) {
    return cmsPages[slug] || null;
  },

  // --- SALON PARTNER MANAGEMENT ---
  getPartnerDashboard() {
    const todayRevenue = bookings
      .filter((b) => b.bookingStatus !== 'CANCELLED')
      .reduce((sum, b) => sum + b.totalAmount, 0);
    return {
      salonName: salons[0].name,
      isOpen: salonIsOpen,
      openingTime: salonOpeningTime,
      closingTime: salonClosingTime,
      payoutWallet: salonPayoutWallet,
      stats: {
        totalBookings: bookings.length,
        pendingCount: bookings.filter((b) => b.bookingStatus === 'ASSIGNED').length,
        confirmedCount: bookings.filter((b) => b.bookingStatus === 'CONFIRMED' || b.bookingStatus === 'IN_PROGRESS').length,
        completedCount: bookings.filter((b) => b.bookingStatus === 'COMPLETED').length,
        todayRevenue,
      },
      bookings,
    };
  },

  updatePartnerBookingStatus(
    bookingId: number,
    status: Booking['bookingStatus'],
    otp?: string,
    stage?: 'BEFORE_SERVICE' | 'AFTER_SERVICE'
  ): { booking?: Booking; error?: string } {
    const b = bookings.find((x) => x.id === bookingId);
    if (!b) return { error: 'Booking not found' };
    if (otp !== undefined && otp !== '') {
      if (otp.trim() !== b.serviceOtp) {
        return { error: `Invalid Service OTP. Please enter the customer's 4-digit OTP.` };
      }
      b.otpVerified = true;
      b.otpVerifiedStage = stage || (status === 'COMPLETED' ? 'AFTER_SERVICE' : 'BEFORE_SERVICE');
    } else if (status === 'IN_PROGRESS' && !b.otpVerified) {
      return { error: 'Please enter the 4-digit Service OTP to verify.' };
    }
    b.bookingStatus = status;
    return { booking: b };
  },

  verifyBookingOtp(
    bookingId: number,
    otp: string,
    stage: 'BEFORE_SERVICE' | 'AFTER_SERVICE' = 'BEFORE_SERVICE'
  ): { booking?: Booking; error?: string } {
    const b = bookings.find((x) => x.id === bookingId);
    if (!b) return { error: 'Booking not found' };
    if (b.bookingStatus === 'CANCELLED') return { error: 'Cannot verify OTP for a cancelled booking' };
    if (otp.trim() !== b.serviceOtp) {
      return { error: `Invalid Service OTP. Expected 4-digit OTP from customer.` };
    }
    b.otpVerified = true;
    b.otpVerifiedStage = stage;
    b.bookingStatus = stage === 'AFTER_SERVICE' ? 'COMPLETED' : 'IN_PROGRESS';
    return { booking: b };
  },

  getPartnerStore() {
    return { products: salonProducts, services };
  },

  addPartnerProduct(payload: { name: string; description?: string; category?: string; price: number; discountPct?: number; stockQty?: number }): SalonProduct {
    const item: SalonProduct = {
      id: ++nextId,
      salonId: 1,
      name: payload.name,
      description: payload.description || '',
      category: payload.category || 'Haircare',
      price: Number(payload.price),
      discountPct: Number(payload.discountPct || 0),
      stockQty: Number(payload.stockQty || 10),
      isActive: true,
    };
    salonProducts.unshift(item);
    return item;
  },

  togglePartnerProduct(productId: number): SalonProduct | null {
    const p = salonProducts.find((x) => x.id === productId);
    if (!p) return null;
    p.isActive = !p.isActive;
    return p;
  },

  addPartnerService(payload: {
    name: string;
    categoryName: string;
    durationMins: number;
    basePrice: number;
    availableAtHome?: boolean;
    homeVisitCharge?: number;
    serviceMode?: 'AT_HOME' | 'AT_SALON' | 'BOTH';
  }): ServiceItem {
    const atHome = Boolean(payload.availableAtHome);
    const svc: ServiceItem = {
      id: ++nextId,
      categoryId: 1,
      categoryName: payload.categoryName || 'Haircut & Styling',
      name: payload.name,
      description: 'Added by Salon Partner',
      durationMins: Number(payload.durationMins || 30),
      basePrice: Number(payload.basePrice),
      memberPrice: Math.round(Number(payload.basePrice) * 0.8),
      availableAtHome: atHome,
      homeVisitCharge: atHome ? Number(payload.homeVisitCharge || 0) : 0,
      serviceMode: atHome ? 'BOTH' : 'AT_SALON',
    };
    services.unshift(svc);
    return svc;
  },

  getPartnerSchedule() {
    return {
      isOpen: salonIsOpen,
      openingTime: salonOpeningTime,
      closingTime: salonClosingTime,
      slots: salonSlotSchedules,
    };
  },

  updatePartnerSchedule(payload: { isOpen?: boolean; openingTime?: string; closingTime?: string; toggleSlot?: string }) {
    if (payload.isOpen !== undefined) salonIsOpen = payload.isOpen;
    if (payload.openingTime) salonOpeningTime = payload.openingTime;
    if (payload.closingTime) salonClosingTime = payload.closingTime;
    if (payload.toggleSlot) {
      const s = salonSlotSchedules.find((x) => x.slotTime === payload.toggleSlot);
      if (s) s.isEnabled = !s.isEnabled;
    }
    return this.getPartnerSchedule();
  },

  // --- C2B: CUSTOMER REQUESTS & SALON QUOTES ---
  listC2bRequests(city?: string): CustomerRequest[] {
    if (!city) return customerRequests;
    const matches = customerRequests.filter((r) => r.city.toLowerCase() === city.toLowerCase());
    return matches.length > 0 ? matches : customerRequests;
  },

  createC2bRequest(payload: {
    userId: number;
    customerName: string;
    serviceMode: 'AT_HOME' | 'AT_SALON';
    title: string;
    details: string;
    city: string;
    preferredDate: string;
    preferredSlot: string;
    budgetAmount: number;
  }): CustomerRequest {
    const req: CustomerRequest = {
      id: ++nextId,
      requestCode: `C2B${Date.now().toString().slice(-4)}`,
      ...payload,
      status: 'OPEN',
      quotes: [],
      createdAt: new Date().toISOString(),
    };
    customerRequests.unshift(req);
    return req;
  },

  submitSalonQuote(
    requestId: number,
    payload: { salonId?: number; salonName?: string; quotedPrice: number; message: string; etaOrSlot: string }
  ): SalonQuote | null {
    const req = customerRequests.find((r) => r.id === requestId);
    if (!req || req.status !== 'OPEN') return null;
    const quote: SalonQuote = {
      id: ++nextId,
      requestId,
      salonId: payload.salonId || 1,
      salonName: payload.salonName || salons[0].name,
      quotedPrice: Number(payload.quotedPrice),
      message: payload.message,
      etaOrSlot: payload.etaOrSlot || req.preferredSlot,
      status: 'PENDING',
      createdAt: new Date().toISOString(),
    };
    req.quotes.unshift(quote);
    return quote;
  },

  acceptSalonQuote(quoteId: number): { request?: CustomerRequest; booking?: Booking; error?: string } {
    for (const req of customerRequests) {
      const quote = req.quotes.find((q) => q.id === quoteId);
      if (quote) {
        req.status = 'ACCEPTED';
        req.quotes.forEach((q) => {
          q.status = q.id === quoteId ? 'ACCEPTED' : 'REJECTED';
        });
        const booking: Booking = {
          id: ++nextId,
          bookingCode: `BRB${Date.now().toString().slice(-6)}`,
          userId: req.userId,
          serviceMode: req.serviceMode,
          salonId: quote.salonId,
          salonName: quote.salonName,
          addressSnapshot: `${req.city} (C2B Custom Request: ${req.requestCode})`,
          appointmentDate: req.preferredDate,
          slotTime: req.preferredSlot,
          serviceOtp: String(Math.floor(1000 + Math.random() * 9000)),
          subtotal: quote.quotedPrice,
          discountAmount: 0,
          pointsRedeemed: 0,
          totalAmount: quote.quotedPrice,
          paymentMode: 'CASH',
          bookingStatus: 'CONFIRMED',
          items: [{ serviceId: 0, serviceName: req.title, unitPrice: quote.quotedPrice, quantity: 1 }],
          createdAt: new Date().toISOString(),
        };
        bookings.unshift(booking);
        return { request: req, booking };
      }
    }
    return { error: 'Quote not found' };
  },

  // --- SALON DAILY COLLECTION TALLY ---
  getDailyTally(dateStr?: string) {
    const today = new Date().toISOString().slice(0, 10);
    const targetDate = dateStr || today;
    const nowMs = new Date(today).getTime();
    const weekCutoffMs = nowMs - 6 * 86400000;
    const currentMonthPrefix = today.slice(0, 7);

    const todayTotal = dailyTallyEntries
      .filter((e) => e.entryDate === today)
      .reduce((s, e) => s + e.amount, 0);

    const weeklyTotal = dailyTallyEntries
      .filter((e) => {
        const ms = new Date(e.entryDate).getTime();
        return ms >= weekCutoffMs && ms <= nowMs;
      })
      .reduce((s, e) => s + e.amount, 0);

    const monthlyTotal = dailyTallyEntries
      .filter((e) => e.entryDate.startsWith(currentMonthPrefix))
      .reduce((s, e) => s + e.amount, 0);

    const dateEntries = dailyTallyEntries.filter((e) => e.entryDate === targetDate);
    const dateTotal = dateEntries.reduce((s, e) => s + e.amount, 0);

    return {
      selectedDate: targetDate,
      dateTotal,
      todayTotal,
      weeklyTotal,
      monthlyTotal,
      entries: dateEntries,
    };
  },

  addDailyTally(payload: {
    entryDate?: string;
    entryTime: string;
    gender: 'MALE' | 'FEMALE' | 'OTHER';
    serviceName: string;
    amount: number;
    paymentMode?: 'CASH' | 'UPI' | 'CARD';
  }): DailyTallyEntry {
    const entry: DailyTallyEntry = {
      id: ++nextId,
      salonId: 1,
      entryDate: payload.entryDate || new Date().toISOString().slice(0, 10),
      entryTime: payload.entryTime,
      gender: payload.gender,
      serviceName: payload.serviceName,
      amount: Number(payload.amount),
      paymentMode: payload.paymentMode || 'CASH',
    };
    dailyTallyEntries.unshift(entry);
    return entry;
  },

  deleteDailyTally(id: number): boolean {
    const idx = dailyTallyEntries.findIndex((e) => e.id === id);
    if (idx === -1) return false;
    dailyTallyEntries.splice(idx, 1);
    return true;
  },

  // --- CUSTOMER REFERRAL (+₹50 INR WALLET) & HAIRCUT SELFIE PAYOUT SETTLEMENT ---
  creditReferralBcp(userId: number): User | null {
    const u = users.find((x) => x.id === userId) || users[0];
    if (!u) return null;
    u.walletPoints += 50;
    walletTransactions.unshift({
      id: ++nextId,
      ownerType: 'CUSTOMER',
      ownerId: u.id,
      txnType: 'CREDIT',
      amountInr: 50,
      referenceId: `REF_${Date.now().toString().slice(-6)}`,
      description: 'Customer Referral Cash Bonus (+₹50)',
      createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16),
    });
    notifications.unshift({
      id: ++nextId,
      userId: u.id,
      serviceMode: 'AT_SALON',
      category: 'PROMOTIONS',
      title: 'Referral Reward Credited (+₹50)',
      body: 'Your friend joined via your referral link! ₹50 added to your INR Wallet — pay directly at any salon.',
      isRead: false,
      createdAt: new Date().toISOString(),
    });
    return u;
  },

  uploadHaircutSelfie(
    bookingId: number,
    selfieUrls: string | string[],
    customerName = 'Verified Customer'
  ): { booking?: Booking; salon?: Salon; error?: string } {
    const b = bookings.find((x) => x.id === bookingId);
    if (!b) return { error: 'Booking not found' };
    if (b.bookingStatus === 'ASSIGNED') {
      return { error: 'Salon must accept the booking before uploading haircut selfie' };
    }
    if (b.bookingStatus === 'CANCELLED') {
      return { error: 'Cannot upload selfie for a cancelled booking' };
    }
    const incoming = (Array.isArray(selfieUrls) ? selfieUrls : [selfieUrls]).filter(Boolean);
    const urls = incoming.length ? incoming : ['selfie_verified.jpg'];
    const wasAlreadySettled = b.salonPayoutStatus === 'SETTLED';

    b.selfiePhotos = [...(b.selfiePhotos || []), ...urls];
    b.selfieUploaded = true;
    b.selfieUrl = b.selfiePhotos[0];
    b.salonPayoutStatus = 'SETTLED';
    b.bookingStatus = 'COMPLETED';

    if (!wasAlreadySettled) {
      salonPayoutWallet += b.subtotal;
      const customer = users.find((u) => u.id === b.userId);
      if (customer) {
        customer.walletPoints += Math.floor(b.totalAmount * 0.05);
      }
      notifications.unshift({
        id: ++nextId,
        userId: b.userId,
        serviceMode: b.serviceMode,
        category: 'ORDERS',
        title: `Haircut Selfie Verified (${b.bookingCode})`,
        body: `10% BCP discount (₹${b.discountAmount}) unlocked & ₹${b.subtotal} settled to ${b.salonName || 'Booked Salon'}!`,
        isRead: false,
        createdAt: new Date().toISOString(),
      });
    }

    const matchedSalon = salons.find((s) => s.id === b.salonId || s.name === b.salonName) || salons[0];
    if (matchedSalon) {
      if (!matchedSalon.customerPhotos) matchedSalon.customerPhotos = [];
      const uploadedAt = new Date().toISOString().slice(0, 10);
      for (const url of urls) {
        matchedSalon.customerPhotos.unshift({
          id: ++nextId,
          url,
          customerName,
          bookingCode: b.bookingCode,
          uploadedAt,
        });
      }
    }
    return { booking: b, salon: matchedSalon };
  },

  updateSalonProfile(payload: {
    salonId?: number;
    name?: string;
    ownerName?: string;
    ownerMobile?: string;
    address?: string;
    city?: string;
    logoUrl?: string;
    offersHomeVisit?: boolean;
  }): Salon {
    const s = salons.find((x) => x.id === (payload.salonId || 1)) || salons[0];
    if (payload.name) s.name = payload.name;
    if (payload.ownerName) s.ownerName = payload.ownerName;
    if (payload.ownerMobile) s.ownerMobile = payload.ownerMobile;
    if (payload.address) s.address = payload.address;
    if (payload.city) s.city = payload.city;
    if (payload.logoUrl) s.logoUrl = payload.logoUrl;
    if (payload.offersHomeVisit !== undefined) s.offersHomeVisit = payload.offersHomeVisit;
    return s;
  },

  addMembershipPlan(payload: { name: string; tagline: string; price: number; durationDays: number; discountPct: number }): MembershipPlan {
    const plan: MembershipPlan = {
      id: ++nextId,
      name: payload.name,
      tagline: payload.tagline,
      price: payload.price,
      durationDays: payload.durationDays,
      atHomeDiscountPct: payload.discountPct,
      atSalonDiscountPct: payload.discountPct,
    };
    membershipPlans.unshift(plan);
    return plan;
  },

  // --- SALON PARTNER SMART BILLING (1-MO FREE TRIAL -> ₹499+2% MONTHLY / 30% OFF YEARLY + EXPIRY LOCK) ---
  isSalonSubscriptionExpired(): boolean {
    return salonSubscription.daysRemaining <= 0;
  },

  setSalonSubscriptionDaysForTest(days: number) {
    salonSubscription.daysRemaining = Math.max(0, Math.floor(days));
    if (days <= 5 && salonSubscription.planType === 'FREE_TRIAL') {
      salonActiveMonths = 2;
    }
    return this.getPartnerBillingSummary();
  },

  getPartnerBillingSummary(monthNumber?: number) {
    const activeMonth = monthNumber ?? salonActiveMonths;
    const baseFee = 499;
    const servicesCount = services.length;
    const bookingsCount = bookings.filter((b) => b.bookingStatus !== 'CANCELLED').length;

    const extraServiceUnits = Math.max(0, Math.floor((servicesCount - 5) / 5));
    const extraBookingUnits = Math.max(0, Math.floor((bookingsCount - 10) / 10));
    const serviceGrowthPct = extraServiceUnits * 2;
    const bookingGrowthPct = extraBookingUnits * 2;
    const totalGrowthPct = Math.min(100, serviceGrowthPct + bookingGrowthPct);

    const grossMonthlyFee = Math.round(baseFee * (1 + totalGrowthPct / 100));
    const activeReferrals = salonPartnerReferrals.filter((r) => r.active);
    const referralDiscountPct = Math.min(50, activeReferrals.length * 10);
    const referralDiscountAmount = Math.round((grossMonthlyFee * referralDiscountPct) / 100);
    const monthlyPayable = Math.max(99, grossMonthlyFee - referralDiscountAmount);

    // Yearly plan = 12 months with 30% OFF
    const yearlyBeforeDiscount = monthlyPayable * 12;
    const yearlyDiscountPct = 30;
    const yearlyPayable = Math.round(yearlyBeforeDiscount * 0.70);
    const yearlySavings = yearlyBeforeDiscount - yearlyPayable;

    const isTrialFree = salonSubscription.planType === 'FREE_TRIAL' && salonSubscription.daysRemaining > 0 && activeMonth <= 1;
    const isExpired = salonSubscription.daysRemaining <= 0;
    const showExpiryWarning = salonSubscription.daysRemaining >= 1 && salonSubscription.daysRemaining <= 5;
    const planLabel =
      salonSubscription.planType === 'YEARLY'
        ? 'Yearly Plan (30% OFF)'
        : salonSubscription.planType === 'MONTHLY'
          ? 'Monthly Plan'
          : '1-Month Free Trial';
    const expiryDateObj = new Date(Date.now() + Math.max(0, salonSubscription.daysRemaining) * 86400000);
    const expiresAt = `${expiryDateObj.getFullYear()}-${String(expiryDateObj.getMonth() + 1).padStart(2, '0')}-${String(expiryDateObj.getDate()).padStart(2, '0')}`;
    const expiresAtFormatted = isExpired
      ? 'Expired'
      : expiryDateObj.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
    const warningMessage = isExpired
      ? 'Your subscription has expired. All booking & service features are locked until you renew.'
      : showExpiryWarning
        ? `Your subscription plan will end in ${salonSubscription.daysRemaining} day${salonSubscription.daysRemaining === 1 ? '' : 's'} (on ${expiresAtFormatted})! Renew now to avoid interruption.`
        : null;

    return {
      salonReferralCode: 'SALON001',
      salonReferralLink: 'https://barbar.app/partner-ref/SALON001',
      planType: salonSubscription.planType,
      planLabel,
      daysRemaining: salonSubscription.daysRemaining,
      expiresAt,
      expiresAtFormatted,
      isExpired,
      showExpiryWarning,
      warningMessage,
      activeMonth,
      isTrialFree,
      baseFee,
      servicesCount,
      bookingsCount,
      serviceGrowthPct,
      bookingGrowthPct,
      totalGrowthPct,
      grossFee: grossMonthlyFee,
      activeReferralsCount: activeReferrals.length,
      referralDiscountPct,
      referralDiscountAmount,
      finalPayable: isTrialFree ? 0 : monthlyPayable,
      monthlyPayable,
      yearlyBeforeDiscount,
      yearlyDiscountPct,
      yearlyPayable,
      yearlySavings,
      referrals: salonPartnerReferrals,
      autoPayMandate: salonAutoPayMandate,
      paymentHistory: salonMembershipPayments,
    };
  },

  addActivatedSalonReferral(referredSalonName: string) {
    const rec = {
      id: ++nextId,
      referredSalonName: referredSalonName || `Partner Salon #${salonPartnerReferrals.length + 1}`,
      active: true,
      discountPct: 10,
    };
    salonPartnerReferrals.unshift(rec);
    return { referral: rec, billing: this.getPartnerBillingSummary() };
  },

  setupRazorpayAutoPay(method: 'UPI_AUTOPAY' | 'CREDIT_CARD', instrumentLabel: string) {
    salonAutoPayMandate = {
      subscriptionId: `sub_Rzp${Date.now().toString(36).toUpperCase().slice(-8)}`,
      method,
      instrumentLabel,
      status: 'ACTIVE',
    };
    return { mandate: salonAutoPayMandate, billing: this.getPartnerBillingSummary() };
  },

  chargeRazorpayAutoPay(billingMonth?: string, planCycle: 'MONTHLY' | 'YEARLY' = 'MONTHLY') {
    const summary = this.getPartnerBillingSummary(Math.max(2, salonActiveMonths));
    if (!salonAutoPayMandate) {
      return { error: 'Please enable Razorpay UPI AutoPay or Credit Card subscription first' };
    }
    const isYearly = planCycle === 'YEARLY';
    const amountPaid = isYearly ? summary.yearlyPayable : summary.monthlyPayable;
    const discountApplied = isYearly ? summary.yearlySavings + summary.referralDiscountAmount * 12 : summary.referralDiscountAmount;

    // Renew & unlock salon immediately!
    salonSubscription.planType = isYearly ? 'YEARLY' : 'MONTHLY';
    salonSubscription.daysRemaining = isYearly ? 365 : 30;
    salonActiveMonths = Math.max(2, salonActiveMonths + 1);

    const payment = {
      id: ++nextId,
      billingMonth: `${billingMonth || new Date().toISOString().slice(0, 7)} (${isYearly ? 'Yearly 30% OFF' : 'Monthly'})`,
      transactionId: `pay_Rzp${Math.random().toString(36).substring(2, 10).toUpperCase()}`,
      subscriptionId: salonAutoPayMandate.subscriptionId,
      method: salonAutoPayMandate.method,
      instrumentLabel: salonAutoPayMandate.instrumentLabel,
      grossAmount: isYearly ? summary.yearlyBeforeDiscount : summary.grossFee,
      referralDiscountAmt: discountApplied,
      amountPaid,
      status: 'PAID' as const,
      paidAt: new Date().toISOString().replace('T', ' ').slice(0, 16),
    };
    salonMembershipPayments.unshift(payment);
    return { payment, billing: this.getPartnerBillingSummary() };
  },

  // --- REAL-TIME INR WALLET (CUSTOMER TOP-UP/PAY + SALON EARNINGS/WITHDRAW) ---
  getCustomerWallet(userId: number) {
    const u = users.find((x) => x.id === userId) || users[0];
    const balanceInr = u ? u.walletPoints : 150;
    const txns = walletTransactions.filter((t) => t.ownerType === 'CUSTOMER' && (!u || t.ownerId === u.id || t.ownerId === 1));
    return { balanceInr, currency: 'INR', transactions: txns };
  },

  addCustomerWalletBalance(userId: number, amountInr: number, method = 'UPI') {
    let u = users.find((x) => x.id === userId) || users[0];
    if (!u) {
      u = {
        id: userId || 1,
        mobile: '9876543210',
        name: 'Barbar Customer',
        email: '',
        dob: '',
        avatarUrl: '',
        referralCode: 'BARB3210',
        walletPoints: 150,
        reminderEnabled: true,
        notificationsEnabled: true,
        role: 'CUSTOMER',
        status: 'ACTIVE',
      };
      users.push(u);
    }
    u.walletPoints += amountInr;
    const txn = {
      id: ++nextId,
      ownerType: 'CUSTOMER' as const,
      ownerId: u.id,
      txnType: 'CREDIT' as const,
      amountInr,
      referenceId: `pay_Rzp${Math.random().toString(36).substring(2, 9).toUpperCase()}`,
      description: `Added INR Wallet Balance via ${method}`,
      createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16),
    };
    walletTransactions.unshift(txn);
    return { balanceInr: u.walletPoints, txn, transactions: this.getCustomerWallet(u.id).transactions };
  },

  getSalonWallet(salonId = 1) {
    const txns = walletTransactions.filter((t) => t.ownerType === 'SALON');
    const totalEarned = txns.filter((t) => t.txnType === 'CREDIT').reduce((s, t) => s + t.amountInr, 0);
    return {
      salonId,
      balanceInr: salonPayoutWallet,
      totalEarned,
      totalWithdrawn: salonTotalWithdrawn,
      currency: 'INR',
      defaultDestination: salonAutoPayMandate?.instrumentLabel || 'rajeshsalon@okaxis',
      transactions: txns,
    };
  },

  withdrawSalonWallet(amountInr: number, destination: string) {
    if (amountInr <= 0) return { error: 'Withdrawal amount must be greater than ₹0' };
    if (amountInr > salonPayoutWallet) {
      return { error: `Insufficient salon wallet balance (Available: ₹${salonPayoutWallet})` };
    }
    salonPayoutWallet -= amountInr;
    salonTotalWithdrawn += amountInr;
    const payoutId = `pout_Rzp${Math.random().toString(36).substring(2, 9).toUpperCase()}`;
    const txn = {
      id: ++nextId,
      ownerType: 'SALON' as const,
      ownerId: 1,
      txnType: 'WITHDRAW' as const,
      amountInr,
      referenceId: payoutId,
      description: `Withdrawn to ${destination}`,
      destination,
      createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16),
    };
    walletTransactions.unshift(txn);
    return { txn, wallet: this.getSalonWallet(1) };
  },

  recordPaymentAttempt(entry: {
    orderId: string;
    paymentId?: string | null;
    purpose: 'WALLET_TOPUP' | 'BOOKING_ONLINE' | 'CUSTOMER_MEMBERSHIP' | 'SALON_SUBSCRIPTION';
    amountInr: number;
    method: string;
    status: 'SUCCESS' | 'FAILED' | 'CANCELLED';
    failureReason?: string | null;
  }) {
    const rec = {
      id: ++nextId,
      orderId: entry.orderId,
      paymentId: entry.paymentId || null,
      purpose: entry.purpose,
      amountInr: entry.amountInr,
      method: entry.method,
      status: entry.status,
      failureReason: entry.failureReason || null,
      createdAt: new Date().toISOString().replace('T', ' ').slice(0, 16),
    };
    paymentLogs.unshift(rec);
    return rec;
  },

  listPaymentHistory() {
    return paymentLogs;
  },

  // --- SUPER ADMIN PLATFORM OVERVIEW & DEEP 360° ANALYTICS ---
  getAdminOverview() {
    const liveCities = this.getRegisteredSalonCities();
    const nonCancelledBookings = bookings.filter((b) => b.bookingStatus !== 'CANCELLED');
    const totalGmv = nonCancelledBookings.reduce((s, b) => s + b.totalAmount, 0);
    const completedBookingsCount = bookings.filter((b) => b.bookingStatus === 'COMPLETED').length;
    const cancelledBookingsCount = bookings.filter((b) => b.bookingStatus === 'CANCELLED').length;
    const subscriptionRevenue = salonMembershipPayments.reduce((s, p) => s + p.amountPaid, 0);
    const billingSummary = this.getPartnerBillingSummary();

    // Seed baseline customers alongside registered users so analytics reflect realistic bookings
    const customerMap = new Map<number, {
      id: number;
      name: string;
      mobile: string;
      walletBalanceInr: number;
      totalBookings: number;
      completedBookings: number;
      totalSpentInr: number;
      salonsVisited: Set<string>;
      lastSalonName: string;
      lastBookingDate: string;
    }>();

    users.filter((u) => u.role === 'CUSTOMER').forEach((u) => {
      customerMap.set(u.id, {
        id: u.id,
        name: u.name || `Customer #${u.id}`,
        mobile: u.mobile,
        walletBalanceInr: u.walletPoints || 0,
        totalBookings: 0,
        completedBookings: 0,
        totalSpentInr: 0,
        salonsVisited: new Set<string>(),
        lastSalonName: '—',
        lastBookingDate: '—',
      });
    });

    for (const b of bookings) {
      if (!customerMap.has(b.userId)) {
        customerMap.set(b.userId, {
          id: b.userId,
          name: b.userId === 1 ? 'Pravin Patil' : b.userId === 2 ? 'Aarav Sharma' : `Customer #${b.userId}`,
          mobile: b.userId === 1 ? '9876543210' : b.userId === 2 ? '9811223344' : `98000000${b.userId}`,
          walletBalanceInr: b.userId === 1 ? 150 : 50,
          totalBookings: 0,
          completedBookings: 0,
          totalSpentInr: 0,
          salonsVisited: new Set<string>(),
          lastSalonName: '—',
          lastBookingDate: '—',
        });
      }
      const c = customerMap.get(b.userId)!;
      c.totalBookings += 1;
      if (b.bookingStatus === 'COMPLETED') c.completedBookings += 1;
      if (b.bookingStatus !== 'CANCELLED') c.totalSpentInr += b.totalAmount;
      if (b.salonName) {
        c.salonsVisited.add(b.salonName);
        c.lastSalonName = b.salonName;
      }
      c.lastBookingDate = b.appointmentDate;
    }

    const customers = Array.from(customerMap.values()).map((c) => ({
      id: c.id,
      name: c.name,
      mobile: c.mobile,
      walletBalanceInr: c.walletBalanceInr,
      totalBookings: c.totalBookings,
      completedBookings: c.completedBookings,
      isRepeatCustomer: c.totalBookings >= 2,
      totalSpentInr: c.totalSpentInr,
      salonsVisitedCount: c.salonsVisited.size,
      lastSalonName: c.lastSalonName,
      lastBookingDate: c.lastBookingDate,
    })).sort((a, b) => b.totalSpentInr - a.totalSpentInr);

    const repeatCustomersCount = customers.filter((c) => c.isRepeatCustomer).length;
    const customerWalletFloat = customers.reduce((s, c) => s + c.walletBalanceInr, 0);

    // Per-Salon Deep Metrics (Wallet Balance, Customers, Repeat Customers, Bookings, GMV)
    const enrichedSalons = salons.map((s) => {
      const sBookings = bookings.filter((b) => b.salonId === s.id || b.salonName === s.name);
      const sActiveBookings = sBookings.filter((b) => b.bookingStatus !== 'CANCELLED');
      const sGmv = sActiveBookings.reduce((sum, b) => sum + b.totalAmount, 0);

      // Unique & repeat customers for THIS salon
      const custBookingCounts = new Map<number, number>();
      sBookings.forEach((b) => custBookingCounts.set(b.userId, (custBookingCounts.get(b.userId) || 0) + 1));
      const uniqueCustomersCount = custBookingCounts.size;
      const salonRepeatCustomersCount = Array.from(custBookingCounts.values()).filter((cnt) => cnt >= 2).length;

      // Per-salon wallet balance & earned/withdrawn
      const sTxns = walletTransactions.filter((t) => t.ownerType === 'SALON' && t.ownerId === s.id);
      const sCredits = sTxns.filter((t) => t.txnType === 'CREDIT').reduce((sum, t) => sum + t.amountInr, 0);
      const sWithdrawn = sTxns.filter((t) => t.txnType === 'WITHDRAW').reduce((sum, t) => sum + t.amountInr, 0);
      const salonWalletBalanceInr = s.id === 1 ? salonPayoutWallet : Math.max(0, sCredits - sWithdrawn);

      return {
        ...s,
        walletBalanceInr: salonWalletBalanceInr,
        walletEarnedInr: s.id === 1 ? Math.max(sCredits, salonPayoutWallet + salonTotalWithdrawn) : sCredits,
        walletWithdrawnInr: s.id === 1 ? salonTotalWithdrawn : sWithdrawn,
        totalBookings: sBookings.length,
        pendingBookings: sBookings.filter((b) => b.bookingStatus === 'ASSIGNED').length,
        activeBookings: sBookings.filter((b) => b.bookingStatus === 'CONFIRMED' || b.bookingStatus === 'IN_PROGRESS').length,
        completedBookings: sBookings.filter((b) => b.bookingStatus === 'COMPLETED').length,
        cancelledBookings: sBookings.filter((b) => b.bookingStatus === 'CANCELLED').length,
        gmvInr: sGmv,
        uniqueCustomersCount,
        repeatCustomersCount: salonRepeatCustomersCount,
        repeatRatePct: uniqueCustomersCount > 0 ? Math.round((salonRepeatCustomersCount / uniqueCustomersCount) * 100) : 0,
        photosCount: (s.customerPhotos || []).length,
        subscriptionPlan: billingSummary.planLabel,
        subscriptionExpiresAt: billingSummary.expiresAtFormatted,
        subscriptionDaysRemaining: billingSummary.daysRemaining,
        subscriptionLocked: billingSummary.isExpired,
      };
    });

    // City-Wise Registered Salons, Customers, Bookings, GMV & Wallet Breakdown
    const cityBreakdown = liveCities.map((city) => {
      const citySalons = enrichedSalons.filter((s) => s.city.toLowerCase() === city.toLowerCase());
      const citySalonIds = new Set(citySalons.map((s) => s.id));
      const citySalonNames = new Set(citySalons.map((s) => s.name));
      const cityBookings = bookings.filter((b) => (b.salonId && citySalonIds.has(b.salonId)) || (b.salonName && citySalonNames.has(b.salonName)));
      const cityCustCounts = new Map<number, number>();
      cityBookings.forEach((b) => cityCustCounts.set(b.userId, (cityCustCounts.get(b.userId) || 0) + 1));
      const avgRating = citySalons.length
        ? Number((citySalons.reduce((sum, s) => sum + s.ratingAvg, 0) / citySalons.length).toFixed(1))
        : 0;
      return {
        city,
        salonsCount: citySalons.length,
        homeVisitSalonsCount: citySalons.filter((s) => s.offersHomeVisit).length,
        totalBookings: cityBookings.length,
        completedBookings: cityBookings.filter((b) => b.bookingStatus === 'COMPLETED').length,
        uniqueCustomers: cityCustCounts.size,
        repeatCustomers: Array.from(cityCustCounts.values()).filter((c) => c >= 2).length,
        gmvInr: cityBookings.filter((b) => b.bookingStatus !== 'CANCELLED').reduce((sum, b) => sum + b.totalAmount, 0),
        salonWalletBalanceInr: citySalons.reduce((sum, s) => sum + s.walletBalanceInr, 0),
        avgRating,
      };
    }).sort((a, b) => b.salonsCount - a.salonsCount || b.gmvInr - a.gmvInr);

    // Payment & Service Mode Splits
    const paymentSplit = {
      WALLET: bookings.filter((b) => b.paymentMode === 'WALLET').length,
      ONLINE: bookings.filter((b) => b.paymentMode === 'ONLINE').length,
      CASH: bookings.filter((b) => b.paymentMode === 'CASH').length,
    };
    const modeSplit = {
      AT_SALON: bookings.filter((b) => b.serviceMode === 'AT_SALON').length,
      AT_HOME: bookings.filter((b) => b.serviceMode === 'AT_HOME').length,
    };

    const totalSalonWalletPool = enrichedSalons.reduce((sum, s) => sum + s.walletBalanceInr, 0);

    return {
      kpis: {
        totalSalons: salons.length,
        liveCitiesCount: liveCities.length,
        liveCities,
        totalCustomers: customers.length,
        repeatCustomersCount,
        repeatCustomerRatePct: customers.length > 0 ? Math.round((repeatCustomersCount / customers.length) * 100) : 0,
        totalBookings: bookings.length,
        pendingBookings: bookings.filter((b) => b.bookingStatus === 'ASSIGNED').length,
        activeBookings: bookings.filter((b) => b.bookingStatus === 'CONFIRMED' || b.bookingStatus === 'IN_PROGRESS').length,
        completedBookings: completedBookingsCount,
        cancelledBookings: cancelledBookingsCount,
        completionRatePct: bookings.length > 0 ? Math.round((completedBookingsCount / bookings.length) * 100) : 0,
        totalGmvInr: totalGmv,
        avgOrderValueInr: nonCancelledBookings.length > 0 ? Math.round(totalGmv / nonCancelledBookings.length) : 0,
        subscriptionRevenueInr: subscriptionRevenue,
        customerWalletFloatInr: customerWalletFloat,
        salonWalletPoolInr: totalSalonWalletPool,
        salonTotalWithdrawnInr: salonTotalWithdrawn,
        openTickets: supportTickets.filter((t) => t.status === 'OPEN').length,
        safetyAlerts: safetyReports.length,
      },
      paymentSplit,
      modeSplit,
      cityBreakdown,
      salons: enrichedSalons,
      customers,
      bookings,
      walletTransactions,
      paymentLogs,
      salonMembershipPayments,
      supportTickets,
      safetyReports,
    };
  },

  adminOnboardSalon(payload: {
    name: string;
    ownerName: string;
    ownerMobile: string;
    city: string;
    address: string;
    offersHomeVisit?: boolean;
  }): Salon {
    const newSalon: Salon = {
      id: ++nextId,
      zoneId: 1,
      name: payload.name,
      ownerName: payload.ownerName,
      ownerMobile: payload.ownerMobile,
      logoUrl: payload.name.split(' ').map((w) => w[0]).join('').slice(0, 2).toUpperCase() || 'BS',
      offersHomeVisit: Boolean(payload.offersHomeVisit ?? true),
      genderType: 'UNISEX',
      address: payload.address,
      city: payload.city.trim(),
      lat: 28.6139,
      lng: 77.209,
      ratingAvg: 5.0,
      reviewCount: 1,
      openingTime: '09:00',
      closingTime: '21:00',
      customerPhotos: [],
    };
    salons.unshift(newSalon);
    return newSalon;
  },

  adminCloseTicket(ticketId: number) {
    const t = supportTickets.find((x) => x.id === ticketId);
    if (!t) return null;
    t.status = 'CLOSED';
    return t;
  },

  rateSalon(salonId: number, rating: number): Salon | null {
    const s = salons.find((x) => x.id === salonId);
    if (!s) return null;
    const totalScore = s.ratingAvg * s.reviewCount + rating;
    s.reviewCount += 1;
    s.ratingAvg = Number((totalScore / s.reviewCount).toFixed(1));
    return s;
  },
};
