export interface User {
  id: number;
  mobile: string;
  name: string;
  email: string;
  dob: string;
  avatarUrl: string | null;
  referralCode: string;
  walletPoints: number;
  reminderEnabled: boolean;
  notificationsEnabled: boolean;
  role: 'CUSTOMER' | 'SALON_OWNER';
  salonId?: number | null;
  status: 'ACTIVE' | 'DELETED';
}

export interface SalonProduct {
  id: number;
  salonId: number;
  name: string;
  description: string;
  category: string;
  price: number;
  discountPct: number;
  stockQty: number;
  isActive: boolean;
}

export interface SlotSchedule {
  slotTime: string;
  isEnabled: boolean;
}

export interface SalonQuote {
  id: number;
  requestId: number;
  salonId: number;
  salonName: string;
  quotedPrice: number;
  message: string;
  etaOrSlot: string;
  status: 'PENDING' | 'ACCEPTED' | 'REJECTED';
  createdAt: string;
}

export interface CustomerRequest {
  id: number;
  requestCode: string;
  userId: number;
  customerName: string;
  serviceMode: 'AT_HOME' | 'AT_SALON';
  title: string;
  details: string;
  city: string;
  preferredDate: string;
  preferredSlot: string;
  budgetAmount: number;
  status: 'OPEN' | 'ACCEPTED' | 'CLOSED';
  quotes: SalonQuote[];
  createdAt: string;
}

export interface DailyTallyEntry {
  id: number;
  salonId: number;
  entryDate: string; // YYYY-MM-DD
  entryTime: string; // e.g. 10:15 AM
  gender: 'MALE' | 'FEMALE' | 'OTHER';
  serviceName: string;
  amount: number;
  paymentMode: 'CASH' | 'UPI' | 'CARD';
}

export interface UserAddress {
  id: number;
  userId: number;
  label: 'HOME' | 'WORK' | 'OTHER';
  title: string;
  fullAddress: string;
  city: string;
  pincode: string;
  lat: number;
  lng: number;
  isDefault: boolean;
}

export interface ServiceableZone {
  id: number;
  cityName: string;
  state: string;
  centerLat: number;
  centerLng: number;
  radiusKm: number;
}

export interface ServiceItem {
  id: number;
  categoryId: number;
  categoryName: string;
  name: string;
  description: string;
  durationMins: number;
  basePrice: number;
  memberPrice: number;
  availableAtHome?: boolean;
  homeVisitCharge?: number;
  serviceMode: 'AT_HOME' | 'AT_SALON' | 'BOTH';
}

export interface SalonCustomerPhoto {
  id: number;
  url: string;
  customerName: string;
  bookingCode: string;
  rating?: number;
  uploadedAt: string;
}

export interface Salon {
  id: number;
  zoneId: number;
  name: string;
  ownerName?: string;
  ownerMobile?: string;
  logoUrl?: string;
  offersHomeVisit?: boolean;
  genderType: 'MEN' | 'WOMEN' | 'UNISEX';
  address: string;
  city: string;
  lat: number;
  lng: number;
  ratingAvg: number;
  reviewCount: number;
  openingTime: string;
  closingTime: string;
  distanceKm?: number;
  customerPhotos?: SalonCustomerPhoto[];
}

export interface BookingItem {
  serviceId: number;
  serviceName: string;
  unitPrice: number;
  quantity: number;
}

export interface Booking {
  id: number;
  bookingCode: string;
  userId: number;
  serviceMode: 'AT_HOME' | 'AT_SALON';
  salonId: number | null;
  salonName: string | null;
  addressSnapshot: string;
  appointmentDate: string;
  slotTime: string;
  serviceOtp: string;
  otpVerified?: boolean;
  otpVerifiedStage?: 'BEFORE_SERVICE' | 'AFTER_SERVICE' | null;
  subtotal: number;
  discountAmount: number;
  pointsRedeemed: number;
  selfieUploaded?: boolean;
  selfieUrl?: string | null;
  selfiePhotos?: string[];
  salonPayoutStatus?: 'PENDING' | 'SETTLED';
  totalAmount: number;
  paymentMode: 'WALLET' | 'ONLINE' | 'CASH';
  walletAmountPaid?: number;
  bookingStatus: 'CONFIRMED' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  items: BookingItem[];
  createdAt: string;
}

export interface MembershipPlan {
  id: number;
  name: string;
  tagline: string;
  price: number;
  durationDays: number;
  atHomeDiscountPct: number;
  atSalonDiscountPct: number;
}

export interface UserMembership {
  id: number;
  userId: number;
  planId: number;
  planName: string;
  startDate: string;
  endDate: string;
  status: 'ACTIVE' | 'EXPIRED';
}

export interface NotificationItem {
  id: number;
  userId: number;
  serviceMode: 'AT_SALON' | 'AT_HOME';
  category: 'ORDERS' | 'PROMOTIONS' | 'OTHERS';
  title: string;
  body: string;
  isRead: boolean;
  createdAt: string;
}

export interface SupportTicket {
  id: number;
  ticketNo: string;
  userId: number;
  subject: string;
  description: string;
  status: 'OPEN' | 'CLOSED';
  adminResponse: string | null;
  createdAt: string;
}

export interface SafetyReport {
  id: number;
  userId: number | null;
  category: string;
  name: string;
  email: string;
  mobile: string;
  message: string;
  status: 'NEW' | 'INVESTIGATING' | 'RESOLVED';
  createdAt: string;
}
