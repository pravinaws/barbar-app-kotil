-- Barbar Application MySQL 8.0 Schema
-- Run: mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS barbar_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE barbar_db;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  mobile VARCHAR(15) NOT NULL UNIQUE,
  name VARCHAR(120) NULL,
  email VARCHAR(160) NULL,
  dob DATE NULL,
  avatar_url VARCHAR(500) NULL,
  referral_code VARCHAR(20) NOT NULL UNIQUE,
  referred_by BIGINT UNSIGNED NULL,
  wallet_points INT NOT NULL DEFAULT 100,
  reminder_enabled TINYINT(1) NOT NULL DEFAULT 1,
  notifications_enabled TINYINT(1) NOT NULL DEFAULT 1,
  role ENUM('CUSTOMER', 'SALON_OWNER') NOT NULL DEFAULT 'CUSTOMER',
  status ENUM('ACTIVE', 'DELETED') NOT NULL DEFAULT 'ACTIVE',
  deleted_at DATETIME NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_users_mobile (mobile),
  CONSTRAINT fk_users_referred_by FOREIGN KEY (referred_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS otp_codes (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  mobile VARCHAR(15) NOT NULL,
  otp_code CHAR(6) NOT NULL,
  channel ENUM('SMS', 'WHATSAPP') NOT NULL DEFAULT 'SMS',
  expires_at DATETIME NOT NULL,
  verified TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_otp_mobile_exp (mobile, expires_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_addresses (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  label ENUM('HOME', 'WORK', 'OTHER') NOT NULL DEFAULT 'HOME',
  title VARCHAR(100) NOT NULL,
  full_address VARCHAR(500) NOT NULL,
  city VARCHAR(100) NOT NULL,
  pincode VARCHAR(12) NULL,
  lat DECIMAL(10, 7) NOT NULL,
  lng DECIMAL(10, 7) NOT NULL,
  is_default TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_addr_user (user_id),
  CONSTRAINT fk_addr_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS serviceable_zones (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  city_name VARCHAR(100) NOT NULL UNIQUE,
  state VARCHAR(100) NOT NULL,
  center_lat DECIMAL(10, 7) NOT NULL,
  center_lng DECIMAL(10, 7) NOT NULL,
  radius_km DECIMAL(6, 2) NOT NULL DEFAULT 25.00,
  supports_at_home TINYINT(1) NOT NULL DEFAULT 1,
  supports_at_salon TINYINT(1) NOT NULL DEFAULT 1,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salons (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  zone_id BIGINT UNSIGNED NOT NULL,
  owner_user_id BIGINT UNSIGNED NULL,
  owner_name VARCHAR(120) NOT NULL DEFAULT 'Salon Owner',
  owner_mobile VARCHAR(15) NULL,
  logo_url VARCHAR(500) NULL,
  name VARCHAR(160) NOT NULL,
  gender_type ENUM('MEN', 'WOMEN', 'UNISEX') NOT NULL DEFAULT 'UNISEX',
  address VARCHAR(300) NOT NULL,
  city VARCHAR(100) NOT NULL,
  lat DECIMAL(10, 7) NOT NULL,
  lng DECIMAL(10, 7) NOT NULL,
  offers_home_visit TINYINT(1) NOT NULL DEFAULT 1,
  rating_avg DECIMAL(2, 1) NOT NULL DEFAULT 4.5,
  review_count INT NOT NULL DEFAULT 0,
  opening_time TIME NOT NULL DEFAULT '09:00:00',
  closing_time TIME NOT NULL DEFAULT '21:00:00',
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_salons_zone (zone_id),
  CONSTRAINT fk_salons_zone FOREIGN KEY (zone_id) REFERENCES serviceable_zones(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salon_reviews (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL,
  booking_id BIGINT UNSIGNED NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  customer_name VARCHAR(120) NOT NULL,
  rating TINYINT NOT NULL,
  comment VARCHAR(400) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_reviews_salon (salon_id),
  CONSTRAINT fk_rev_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS service_categories (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  icon_name VARCHAR(60) NOT NULL DEFAULT 'cut',
  sort_order INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS services (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  category_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(160) NOT NULL,
  description VARCHAR(400) NULL,
  duration_mins INT NOT NULL DEFAULT 30,
  base_price DECIMAL(10, 2) NOT NULL,
  member_price DECIMAL(10, 2) NOT NULL,
  available_at_home TINYINT(1) NOT NULL DEFAULT 0,
  home_visit_charge DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  service_mode ENUM('AT_HOME', 'AT_SALON', 'BOTH') NOT NULL DEFAULT 'BOTH',
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  INDEX idx_services_mode (service_mode),
  CONSTRAINT fk_services_cat FOREIGN KEY (category_id) REFERENCES service_categories(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  booking_code VARCHAR(24) NOT NULL UNIQUE,
  user_id BIGINT UNSIGNED NOT NULL,
  service_mode ENUM('AT_HOME', 'AT_SALON') NOT NULL,
  salon_id BIGINT UNSIGNED NULL,
  salon_name VARCHAR(160) NULL,
  address_snapshot VARCHAR(500) NULL,
  appointment_date DATE NOT NULL,
  slot_time VARCHAR(20) NOT NULL,
  service_otp CHAR(4) NOT NULL,
  otp_verified TINYINT(1) NOT NULL DEFAULT 0,
  otp_verified_stage ENUM('BEFORE_SERVICE', 'AFTER_SERVICE') NULL,
  subtotal DECIMAL(10, 2) NOT NULL,
  discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  points_redeemed INT NOT NULL DEFAULT 0,
  haircut_selfie_url VARCHAR(500) NULL,
  selfie_photos_json JSON NULL,
  selfie_verified TINYINT(1) NOT NULL DEFAULT 0,
  salon_payout_status ENUM('PENDING', 'SETTLED') NOT NULL DEFAULT 'PENDING',
  total_amount DECIMAL(10, 2) NOT NULL,
  payment_mode ENUM('ONLINE', 'CASH') NOT NULL DEFAULT 'CASH',
  payment_status ENUM('PENDING', 'PAID', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
  booking_status ENUM('CONFIRMED', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_bookings_user (user_id, created_at DESC),
  CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS booking_items (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  booking_id BIGINT UNSIGNED NOT NULL,
  service_id BIGINT UNSIGNED NOT NULL,
  service_name VARCHAR(160) NOT NULL,
  unit_price DECIMAL(10, 2) NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  CONSTRAINT fk_booking_items_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS membership_plans (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  tagline VARCHAR(255) NOT NULL,
  price DECIMAL(10, 2) NOT NULL,
  duration_days INT NOT NULL,
  at_home_discount_pct INT NOT NULL DEFAULT 15,
  at_salon_discount_pct INT NOT NULL DEFAULT 20,
  is_active TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_memberships (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  plan_id BIGINT UNSIGNED NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  status ENUM('ACTIVE', 'EXPIRED', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_um_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_um_plan FOREIGN KEY (plan_id) REFERENCES membership_plans(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  service_mode ENUM('AT_SALON', 'AT_HOME') NOT NULL,
  category ENUM('ORDERS', 'PROMOTIONS', 'OTHERS') NOT NULL,
  title VARCHAR(160) NOT NULL,
  body VARCHAR(500) NOT NULL,
  is_read TINYINT(1) NOT NULL DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_notif_user_filter (user_id, service_mode, category),
  CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS support_tickets (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  ticket_no VARCHAR(24) NOT NULL UNIQUE,
  user_id BIGINT UNSIGNED NOT NULL,
  subject VARCHAR(200) NOT NULL,
  description TEXT NOT NULL,
  status ENUM('OPEN', 'CLOSED') NOT NULL DEFAULT 'OPEN',
  admin_response TEXT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_tickets_user (user_id, status),
  CONSTRAINT fk_tickets_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS safety_reports (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NULL,
  category VARCHAR(120) NOT NULL,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL,
  mobile VARCHAR(15) NOT NULL,
  message TEXT NOT NULL,
  status ENUM('NEW', 'INVESTIGATING', 'RESOLVED') NOT NULL DEFAULT 'NEW',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cms_pages (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  slug VARCHAR(60) NOT NULL UNIQUE,
  title VARCHAR(160) NOT NULL,
  content TEXT NOT NULL,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salon_products (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(160) NOT NULL,
  description VARCHAR(400) NULL,
  category VARCHAR(80) NOT NULL DEFAULT 'Haircare',
  price DECIMAL(10, 2) NOT NULL,
  discount_pct INT NOT NULL DEFAULT 0,
  stock_qty INT NOT NULL DEFAULT 10,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_sp_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salon_slot_schedules (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL,
  slot_time VARCHAR(20) NOT NULL,
  is_enabled TINYINT(1) NOT NULL DEFAULT 1,
  UNIQUE KEY uq_salon_slot (salon_id, slot_time),
  CONSTRAINT fk_ss_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- C2B: Customer posts custom grooming requests; Salons submit competitive quotes
CREATE TABLE IF NOT EXISTS customer_requests (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  request_code VARCHAR(24) NOT NULL UNIQUE,
  user_id BIGINT UNSIGNED NOT NULL,
  customer_name VARCHAR(120) NOT NULL,
  service_mode ENUM('AT_HOME', 'AT_SALON') NOT NULL DEFAULT 'AT_HOME',
  title VARCHAR(200) NOT NULL,
  details TEXT NOT NULL,
  city VARCHAR(100) NOT NULL,
  preferred_date DATE NOT NULL,
  preferred_slot VARCHAR(20) NOT NULL,
  budget_amount DECIMAL(10, 2) NOT NULL,
  status ENUM('OPEN', 'ACCEPTED', 'CLOSED') NOT NULL DEFAULT 'OPEN',
  accepted_quote_id BIGINT UNSIGNED NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_c2b_city_status (city, status),
  CONSTRAINT fk_c2b_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salon_quotes (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  request_id BIGINT UNSIGNED NOT NULL,
  salon_id BIGINT UNSIGNED NOT NULL,
  salon_name VARCHAR(160) NOT NULL,
  quoted_price DECIMAL(10, 2) NOT NULL,
  message VARCHAR(300) NOT NULL,
  eta_or_slot VARCHAR(40) NOT NULL,
  status ENUM('PENDING', 'ACCEPTED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_quotes_req (request_id),
  CONSTRAINT fk_quote_req FOREIGN KEY (request_id) REFERENCES customer_requests(id) ON DELETE CASCADE,
  CONSTRAINT fk_quote_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Salon Daily Customer Collection Tally (Walk-in / Daily Cash & UPI Register)
CREATE TABLE IF NOT EXISTS salon_daily_tally (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL,
  entry_date DATE NOT NULL,
  entry_time VARCHAR(16) NOT NULL,
  gender ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL DEFAULT 'MALE',
  service_id BIGINT UNSIGNED NULL,
  service_name VARCHAR(160) NOT NULL,
  amount DECIMAL(10, 2) NOT NULL,
  payment_mode ENUM('CASH', 'UPI', 'CARD') NOT NULL DEFAULT 'CASH',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_tally_salon_date (salon_id, entry_date),
  CONSTRAINT fk_tally_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Salon-to-Salon Partner Referrals & Smart Dynamic Monthly Billing (₹499 Base + 2% Smart Ratio, 10% OFF/mo)
CREATE TABLE IF NOT EXISTS salon_partner_referrals (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  referrer_salon_id BIGINT UNSIGNED NOT NULL,
  referred_salon_name VARCHAR(160) NOT NULL,
  referral_code VARCHAR(32) NOT NULL,
  first_booking_completed TINYINT(1) NOT NULL DEFAULT 0,
  discount_pct_earned INT NOT NULL DEFAULT 10,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_spr_salon FOREIGN KEY (referrer_salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Salon Active Subscription Plan & Expiry Tracking (1-Mo Free Trial -> Monthly / Yearly 30% OFF)
CREATE TABLE IF NOT EXISTS salon_subscriptions (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL UNIQUE,
  plan_type ENUM('FREE_TRIAL', 'MONTHLY', 'YEARLY') NOT NULL DEFAULT 'FREE_TRIAL',
  started_at DATE NOT NULL,
  expires_at DATE NOT NULL,
  is_locked TINYINT(1) NOT NULL DEFAULT 0,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_sub_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Razorpay Payment Attempts & Receipts (Success / Failed / Cancelled across all flows)
CREATE TABLE IF NOT EXISTS payment_transactions (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  order_id VARCHAR(80) NOT NULL,
  payment_id VARCHAR(80) NULL,
  purpose ENUM('WALLET_TOPUP', 'BOOKING_ONLINE', 'CUSTOMER_MEMBERSHIP', 'SALON_SUBSCRIPTION') NOT NULL,
  amount_inr DECIMAL(10, 2) NOT NULL,
  method VARCHAR(40) NOT NULL DEFAULT 'UPI',
  status ENUM('SUCCESS', 'FAILED', 'CANCELLED') NOT NULL,
  failure_reason VARCHAR(255) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_pay_status (status, created_at DESC)
) ENGINE=InnoDB;

-- Real-Time INR Wallet Ledger (Customer Top-Up / Pay to Salon + Salon Earnings / Withdraw to UPI/Bank)
CREATE TABLE IF NOT EXISTS wallet_transactions (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  owner_type ENUM('CUSTOMER', 'SALON') NOT NULL,
  owner_id BIGINT UNSIGNED NOT NULL,
  txn_type ENUM('CREDIT', 'DEBIT', 'WITHDRAW') NOT NULL,
  amount_inr DECIMAL(10, 2) NOT NULL,
  reference_id VARCHAR(80) NOT NULL,
  description VARCHAR(255) NOT NULL,
  destination VARCHAR(160) NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_wallet_owner (owner_type, owner_id, created_at DESC)
) ENGINE=InnoDB;

-- Customer Uploaded Haircut Photos Displayed on Salon Reviews & Photos Gallery
CREATE TABLE IF NOT EXISTS salon_customer_photos (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL,
  booking_id BIGINT UNSIGNED NULL,
  booking_code VARCHAR(24) NOT NULL,
  customer_name VARCHAR(120) NOT NULL,
  photo_url TEXT NOT NULL,
  rating TINYINT UNSIGNED NULL,
  uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_scp_salon (salon_id, uploaded_at DESC),
  CONSTRAINT fk_scp_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salon_billing_cycles (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL,
  billing_month CHAR(7) NOT NULL, -- YYYY-MM
  base_fee DECIMAL(10, 2) NOT NULL DEFAULT 499.00,
  services_count INT NOT NULL DEFAULT 0,
  bookings_count INT NOT NULL DEFAULT 0,
  growth_pct INT NOT NULL DEFAULT 0,
  referral_discount_pct INT NOT NULL DEFAULT 0,
  final_payable DECIMAL(10, 2) NOT NULL,
  razorpay_subscription_id VARCHAR(80) NULL,
  razorpay_payment_id VARCHAR(80) NULL,
  payment_method ENUM('UPI_AUTOPAY', 'CREDIT_CARD') NULL,
  status ENUM('TRIAL_FREE', 'DUE', 'PAID') NOT NULL DEFAULT 'TRIAL_FREE',
  paid_at DATETIME NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_sbc_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS salon_autopay_mandates (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  salon_id BIGINT UNSIGNED NOT NULL UNIQUE,
  razorpay_subscription_id VARCHAR(80) NOT NULL,
  method ENUM('UPI_AUTOPAY', 'CREDIT_CARD') NOT NULL,
  instrument_label VARCHAR(120) NOT NULL, -- e.g. rajeshsalon@okaxis or VISA •••• 4242
  status ENUM('ACTIVE', 'PAUSED', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_sam_salon FOREIGN KEY (salon_id) REFERENCES salons(id) ON DELETE CASCADE
) ENGINE=InnoDB;
