# Barbar — Android & iOS Application Architecture & Development Plan

**Tech Stack:** Angular (v18/19) + Ionic (v8) + Capacitor (v6/7) · Node.js (Express + TypeScript) · MySQL 8.0  
**Target Platforms:** Android (Google Play) & iOS (Apple App Store) + Admin/Partner Web Portal  
**Reference Source:** Google Drive `barbar` folder (`IMG_5580.PNG` – `IMG_5594.PNG`, modeled on a dual-mode **At Home** & **At the Salon** grooming/salon booking platform)

---

## 1. Reference Screen-to-Module Mapping

All 15 reference screenshots from the Drive folder map directly to the following core application screens and backend modules:

| Screenshot(s) | Screen Name | Core Functionality Identified |
| :--- | :--- | :--- |
| `IMG_5594.PNG` | **Login / Sign Up** | 10-digit mobile number input, Send OTP via **SMS** or **WhatsApp**, **Continue as Guest** mode, Terms/Privacy/Content Policy links. |
| `IMG_5580.PNG` | **Home & Serviceability Shell** | Location selector header, Cart icon, 4-tab bottom navigation (**Home**, **At Home**, **At the Salon**, **Profile**), geo-fenced "Arriving Soon" fallback showing active cities when user is outside serviceable zones. |
| `IMG_5581.PNG`, `IMG_5587.PNG` | **Select Location / Manage Address** | Address/place autocomplete search, GPS **Use Current Location** with reverse geocoding, `+ Add Address` for saved addresses. |
| `IMG_5582.PNG` | **My Profile Hub** | Avatar + mobile number, Notification Bell & Settings icons, 3 quick cards (**My Bookings**, **Refer & Earn**, **Help & Support**), menu list (Edit Profile, Membership, Addresses, About, Privacy, T&C, Safety Issue, Delete Account). |
| `IMG_5583.PNG` | **Notifications Center** | Segmented filter (**AT THE SALON** \| **AT HOME**) with sub-tabs (**Orders**, **Promotions**, **Others**). |
| `IMG_5584.PNG` | **Settings** | Toggle switches for **Reminder** (appointment reminders) and **Notifications** (push notifications). |
| `IMG_5585.PNG` | **Edit Profile** | Profile photo upload (camera/gallery), Name, Email Address, Date of Birth (Birthday), Save Details, Delete shortcut. |
| `IMG_5586.PNG` | **My Membership Plan** | Promotional hero for **At Home & At the Salon** memberships + **Explore Membership Plans** CTA. |
| `IMG_5588.PNG` | **About Us** | Platform overview: Salon & At-Home booking, **Loyalty Cash Points** wallet (earned on spend, redeemable on bookings/products), and optional **In-App Grooming Shop** (Haircare, Skincare, Bodycare, Appliances). |
| `IMG_5589.PNG`, `IMG_5590.PNG` | **Privacy Policy & T&C** | CMS-managed legal pages; defines **Appointment Slots**, **OTP-verified service start/completion**, and online/offline payment modes. |
| `IMG_5591.PNG` | **Report a Safety Emergency** | High-priority incident/accident reporting form (Category dropdown, Name, Email, Mobile, Message) with safety disclaimer. |
| `IMG_5592.PNG` | **Security Settings / Delete Account** | Permanent account deletion flow warning about loss of bookings, transactions, referrals, and loyalty points (mandatory for iOS/Android store approval). |
| `IMG_5593.PNG` | **Support Tickets** | Ticket tracker with **Open Queries** & **Closed Queries** tabs and `+ Add Ticket` action. |

---

## 2. High-Level System Architecture

```mermaid
flowchart TB
    subgraph Clients["Client Applications"]
        Mobile["Barbar Mobile App\nIonic 8 + Angular + Capacitor\n(Android & iOS)"]
        Admin["Admin & Salon Partner Portal\nAngular Web App"]
    end

    subgraph API["Backend Layer (Node.js + Express + TypeScript)"]
        Gateway["REST API + JWT Auth Middleware\nRate Limiting & Validation (Zod/Joi)"]
        Socket["Socket.IO\n(Live Booking Status & Slot Updates)"]
        Cron["Scheduled Jobs (node-cron / BullMQ)\nBooking Reminders & Membership Expiry"]
    end

    subgraph Data["Data & Cache Layer"]
        MySQL[("MySQL 8.0\nPrimary Relational DB\n(InnoDB + Spatial Indexes)")]
        Redis[("Redis\nOTP TTL, Slot Locks,\nSession/Rate Limit Cache")]
    end

    subgraph External["Third-Party Integrations"]
        OTP["SMS & WhatsApp OTP\n(MSG91 / Twilio / Meta API)"]
        Maps["Google Maps & Places API\n(Geocoding & Distance)"]
        Pay["Payment Gateway\n(Razorpay / Stripe)"]
        Push["Firebase Cloud Messaging (FCM)\nPush Notifications"]
        Storage["AWS S3 / Cloudinary\nAvatars & Service Media"]
    end

    Mobile --> Gateway
    Mobile -.-> Socket
    Admin --> Gateway
    Gateway --> MySQL
    Gateway --> Redis
    Socket --> Redis
    Cron --> MySQL
    Cron --> Push
    Gateway --> OTP
    Gateway --> Maps
    Gateway --> Pay
    Gateway --> Push
    Gateway --> Storage
```

---

## 3. Frontend Architecture (Angular + Ionic + Capacitor)

### 3.1 Core Stack & Native Plugins
- **Framework:** Angular 18/19 (Standalone Components, Signals for reactive state, Reactive Forms) + Ionic 8
- **Native Runtime:** Capacitor 6/7 for native Android (`.aab`/`.apk`) and iOS (`.ipa`) builds
- **Capacitor Plugins:**
  - `@capacitor/geolocation` — GPS detection for "Use current location" and serviceability checks
  - `@capacitor/camera` — Profile avatar capture/upload & support ticket attachments
  - `@capacitor/push-notifications` — FCM (Android) & APNs (iOS) for Orders, Promotions, Reminders
  - `@capacitor/preferences` — Secure local storage for JWT/refresh tokens, guest session, and selected address
  - `@capacitor/share` — Native share sheet for "Refer And Earn"
  - `@capacitor/app` & `@capacitor/browser` — Deep links, payment callbacks, and app lifecycle

### 3.2 Recommended Project Folder Structure
```text
barbar-mobile/
├── android/                           # Capacitor Android native project
├── ios/                               # Capacitor iOS native project
├── capacitor.config.ts
└── src/
    ├── theme/
    │   └── variables.scss             # Brand tokens (#E6007E primary magenta, #000000 CTA, #FFFFFF surface)
    └── app/
        ├── core/
        │   ├── guards/                # auth.guard.ts, guest-or-auth.guard.ts, serviceable-zone.guard.ts
        │   ├── interceptors/          # jwt.interceptor.ts, error.interceptor.ts
        │   ├── services/              # auth.service.ts, location.service.ts, cart.service.ts,
        │   │                          # booking.service.ts, push.service.ts, api.service.ts
        │   └── models/                # TypeScript interfaces for User, Salon, Service, Booking, Cart
        ├── shared/
        │   ├── components/            # location-header, service-card, slot-picker, otp-input, empty-state
        │   └── pipes/                 # currency-inr.pipe.ts, distance.pipe.ts
        ├── tabs/                      # 4-Tab Shell (Home | At Home | At the Salon | Profile)
        └── pages/
            ├── auth/                  # login (SMS/WhatsApp OTP + Guest), otp-verify
            ├── home/                  # landing dashboard + "Arriving Soon" unserviceable view
            ├── location/              # select-location, add-edit-address, manage-addresses
            ├── at-home/               # category list, service catalog, stylist/slot selection
            ├── at-salon/              # nearby salon list, salon detail, service menu, slot selection
            ├── shop/                  # (Phase 2/3) in-app grooming eCommerce catalog
            ├── cart/                  # cart summary, Cash Points redemption, coupon, checkout
            ├── bookings/              # my-bookings (Upcoming/Past), booking-detail (with Service OTP)
            ├── membership/            # my-membership, explore-plans, checkout
            ├── referral/              # refer-and-earn, referral history & wallet points
            ├── notifications/         # At Salon / At Home -> Orders / Promotions / Others
            ├── profile/               # profile-hub, edit-profile, settings, delete-account
            ├── support/               # support-tickets (Open/Closed), add-ticket, safety-emergency
            └── legal/                 # about-us, privacy-policy, terms-and-conditions
```

### 3.3 Key Frontend Flows
1. **Guest vs. Authenticated Flow:** Users tapping **Continue as Guest** can browse locations, check serviceability, view salons/services, and explore membership plans. Attempting to checkout, book, view profile details, or submit tickets opens an inline Login/OTP modal and seamlessly resumes the action.
2. **Geo-Fenced Serviceability:** On app launch or address change, the app sends `(lat, lng)` to `/api/v1/zones/check`.
   - If **unserviceable**: Home displays the "Arriving Soon" screen with active cities list, and `At Home` / `At the Salon` tabs show disabled/locked state (matching `IMG_5580.PNG`).
   - If **serviceable**: Full Home feed, `At Home`, and `At the Salon` tabs unlock dynamically.
3. **Cart Separation Rule:** Cart items are tagged by `service_mode` (`AT_HOME`, `AT_SALON`, or `SHOP`). Mixing At-Home and At-Salon in a single checkout prompts the user to either complete or clear the existing cart, keeping scheduling and fulfillment clean.

---

## 4. Backend Architecture (Node.js + Express + TypeScript)

### 4.1 Layered Modular Structure
```text
barbar-api/
├── src/
│   ├── config/                # env.ts, db.ts (MySQL2 pool), redis.ts, firebase.ts, razorpay.ts
│   ├── middleware/            # auth.middleware.ts, role.middleware.ts, validate.middleware.ts,
│   │                          # rateLimit.middleware.ts, errorHandler.middleware.ts
│   ├── jobs/                  # bookingReminder.job.ts, slotLockCleanup.job.ts, membershipExpiry.job.ts
│   ├── utils/                 # jwt.ts, otp.ts, geo.ts (Haversine/Polygon), response.ts
│   ├── modules/
│   │   ├── auth/              # OTP via SMS/WhatsApp, verify, refresh token, guest token, delete account
│   │   ├── users/             # profile CRUD, avatar upload, notification/reminder settings
│   │   ├── locations/         # user addresses CRUD, serviceable zones check, Google Places proxy
│   │   ├── catalog/           # categories, services, salons, barbers/stylists, availability slots
│   │   ├── cart/              # add/update/remove items, coupon & loyalty point calculation
│   │   ├── bookings/          # create booking, slot locking, service-start OTP, cancel/reschedule
│   │   ├── payments/          # order creation, webhook verification, refunds
│   │   ├── memberships/       # plan listing, purchase, active benefit calculation
│   │   ├── wallet/            # Cash Points ledger, earn/redeem rules, Refer & Earn tracking
│   │   ├── notifications/     # segmented inbox (At Salon / At Home x Orders / Promos / Others), FCM push
│   │   ├── support/           # Open/Closed support tickets, safety emergency alerts
│   │   └── cms/               # About Us, Privacy Policy, Terms & Conditions
│   └── server.ts
└── migrations/                # SQL migrations (Knex / Prisma / Sequelize / raw versioned SQL)
```

### 4.2 Core REST API Endpoints (`/api/v1`)

| Module | Method & Endpoint | Description |
| :--- | :--- | :--- |
| **Auth** | `POST /auth/send-otp` | Send 6-digit OTP to 10-digit mobile via `channel: "SMS" \| "WHATSAPP"` (rate-limited via Redis). |
| | `POST /auth/verify-otp` | Verify OTP, create/fetch user, return `accessToken` + `refreshToken`. |
| | `POST /auth/guest` | Issue short-lived guest session token for browsing. |
| | `DELETE /auth/account` | Soft-delete/anonymize user, revoke tokens, clear referrals & points (`IMG_5592.PNG`). |
| **Locations** | `POST /zones/check` | Check if `(lat, lng)` is inside an active serviceable city/zone; return active cities list. |
| | `GET/POST/PUT/DELETE /addresses` | Manage saved user addresses (`IMG_5581.PNG`, `IMG_5587.PNG`). |
| **Catalog** | `GET /home?zoneId=&lat=&lng=` | Banners, featured categories, nearby top salons, at-home packages. |
| | `GET /services?mode=AT_HOME\|AT_SALON` | Filterable service catalog with duration, pricing, and member discount. |
| | `GET /salons?lat=&lng=&radius=` | Nearby salons sorted by distance/rating with available time slots. |
| | `GET /slots?mode=&salonId=&date=` | Real-time available appointment slots. |
| **Cart & Bookings** | `GET/POST/DELETE /cart` | Persistent user cart with coupon & Cash Points preview. |
| | `POST /bookings` | Lock slot in MySQL transaction, create booking, generate 4-digit **Service OTP**. |
| | `GET /bookings?status=UPCOMING\|PAST` | User's booking history (`My bookings`). |
| | `POST /bookings/:id/verify-otp` | Partner/barber enters customer's Service OTP to start/complete appointment. |
| **Membership** | `GET /memberships/plans` | List available At-Home & At-Salon membership tiers. |
| | `GET /memberships/me` | Current user's active membership status & savings (`IMG_5586.PNG`). |
| | `POST /memberships/subscribe` | Initiate membership purchase via payment gateway. |
| **Wallet & Refer** | `GET /wallet/summary` | Cash Points balance, transaction ledger, and referral code/link. |
| **Notifications** | `GET /notifications?mode=&category=` | Paginated inbox filtered by `AT_SALON \| AT_HOME` and `ORDERS \| PROMOTIONS \| OTHERS` (`IMG_5583.PNG`). |
| | `PATCH /users/settings` | Toggle `reminder_enabled` and `notifications_enabled` (`IMG_5584.PNG`). |
| **Support & Safety** | `GET/POST /support/tickets` | List Open/Closed queries & create new support ticket (`IMG_5593.PNG`). |
| | `POST /safety/report` | Submit urgent accident/abuse emergency report + trigger immediate admin email/SMS alert (`IMG_5591.PNG`). |
| **CMS** | `GET /cms/:slug` | Fetch `about-us`, `privacy-policy`, `terms-and-conditions`. |

---

## 5. Database Design (MySQL 8.0)

### 5.1 Entity-Relationship Overview

```mermaid
erDiagram
    USERS ||--o{ USER_ADDRESSES : has
    USERS ||--o{ BOOKINGS : places
    USERS ||--o{ USER_MEMBERSHIPS : subscribes
    USERS ||--o{ WALLET_TRANSACTIONS : earns_spends
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ SUPPORT_TICKETS : opens
    USERS ||--o{ SAFETY_REPORTS : submits
    SERVICEABLE_ZONES ||--o{ SALONS : contains
    SALONS ||--o{ BARBERS : employs
    SALONS ||--o{ SALON_SERVICES : offers
    SERVICE_CATEGORIES ||--o{ SERVICES : groups
    SERVICES ||--o{ SALON_SERVICES : mapped_to
    BOOKINGS ||--|{ BOOKING_ITEMS : includes
    BOOKINGS ||--o{ PAYMENTS : paid_via
    MEMBERSHIP_PLANS ||--o{ USER_MEMBERSHIPS : defines
```

### 5.2 Core MySQL Tables & Schema Strategy

All tables use `InnoDB`, `utf8mb4_unicode_ci`, and standard `created_at` / `updated_at` timestamps.

1. **`users`**
   - `id` (BIGINT PK), `mobile` (VARCHAR(15) UNIQUE), `name`, `email`, `dob` (DATE), `avatar_url`, `referral_code` (UNIQUE), `referred_by` (FK -> `users.id`), `wallet_points` (INT DEFAULT 0), `reminder_enabled` (TINYINT(1) DEFAULT 1), `notifications_enabled` (TINYINT(1) DEFAULT 1), `status` (`ACTIVE` | `DELETED`), `deleted_at` (DATETIME NULL).
2. **`user_devices`**
   - `id`, `user_id` (FK), `fcm_token`, `platform` (`ANDROID` | `IOS`), `device_id`, `last_active_at`.
3. **`user_addresses`**
   - `id`, `user_id` (FK), `label` (`HOME` | `WORK` | `OTHER`), `address_line1`, `address_line2`, `landmark`, `city`, `pincode`, `lat` (DECIMAL(10,8)), `lng` (DECIMAL(11,8)), `is_default` (TINYINT(1)).
4. **`serviceable_zones`**
   - `id`, `city_name`, `state`, `center_lat`, `center_lng`, `radius_km`, `boundary_polygon` (POLYGON, Spatial Index), `is_active` (TINYINT(1)), `supports_at_home`, `supports_at_salon`.
5. **`salons`**
   - `id`, `zone_id` (FK), `owner_user_id`, `name`, `gender_type` (`MEN` | `WOMEN` | `UNISEX`), `address`, `lat`, `lng`, `location_point` (POINT, Spatial Index), `rating_avg` (DECIMAL(2,1)), `opening_time`, `closing_time`, `is_active`.
6. **`barbers`** (Service Providers for both At-Home & At-Salon)
   - `id`, `salon_id` (FK NULL for independent At-Home pros), `zone_id` (FK), `name`, `mobile`, `specialization`, `mode` (`AT_HOME` | `AT_SALON` | `BOTH`), `rating_avg`, `is_available`.
7. **`service_categories` & `services`**
   - `service_categories`: `id`, `name` (Haircut, Beard & Shave, Facial, Spa, etc.), `icon_url`, `sort_order`.
   - `services`: `id`, `category_id` (FK), `name`, `description`, `duration_mins`, `base_price` (DECIMAL(10,2)), `member_price`, `service_mode` (`AT_HOME` | `AT_SALON` | `BOTH`), `image_url`, `is_active`.
8. **`salon_services`**
   - `id`, `salon_id` (FK), `service_id` (FK), `custom_price`, `duration_mins`, `is_available`.
9. **`carts` & `cart_items`**
   - `carts`: `id`, `user_id` (FK), `service_mode` (`AT_HOME` | `AT_SALON` | `SHOP`), `salon_id` (FK NULL), `coupon_code`, `points_applied`.
   - `cart_items`: `id`, `cart_id` (FK), `service_id` (FK), `quantity`, `unit_price`.
10. **`bookings` & `booking_items`**
    - `bookings`: `id`, `booking_code` (UNIQUE), `user_id` (FK), `service_mode` (`AT_HOME` | `AT_SALON`), `salon_id` (FK NULL), `barber_id` (FK NULL), `address_id` (FK NULL), `appointment_date` (DATE), `slot_start_time` (TIME), `slot_end_time` (TIME), `service_otp` (CHAR(4)), `subtotal`, `discount_amount`, `points_redeemed`, `tax_amount`, `total_amount`, `payment_mode` (`ONLINE` | `CASH`), `payment_status` (`PENDING` | `PAID` | `REFUNDED`), `booking_status` (`CONFIRMED` | `ASSIGNED` | `IN_PROGRESS` | `COMPLETED` | `CANCELLED`).
    - `booking_items`: `id`, `booking_id` (FK), `service_id` (FK), `service_name_snapshot`, `price_snapshot`, `duration_mins`, `quantity`.
    - **Double-Booking Prevention:** Composite index on `(barber_id, appointment_date, slot_start_time)` + transactional `SELECT ... FOR UPDATE` when confirming a slot.
11. **`payments`**
    - `id`, `booking_id` (FK NULL), `user_membership_id` (FK NULL), `gateway` (`RAZORPAY` | `STRIPE`), `gateway_order_id`, `gateway_payment_id`, `amount`, `currency`, `status`, `webhook_payload` (JSON).
12. **`membership_plans` & `user_memberships`**
    - `membership_plans`: `id`, `name`, `description`, `price`, `duration_days`, `at_home_discount_pct`, `at_salon_discount_pct`, `free_bookings_count`, `is_active`.
    - `user_memberships`: `id`, `user_id` (FK), `plan_id` (FK), `start_date`, `end_date`, `status` (`ACTIVE` | `EXPIRED` | `CANCELLED`).
13. **`wallet_transactions` & `referrals`**
    - `wallet_transactions`: `id`, `user_id` (FK), `type` (`CREDIT` | `DEBIT`), `source` (`BOOKING_REWARD` | `REFERRAL` | `BOOKING_REDEMPTION` | `EXPIRED`), `points`, `reference_id`, `balance_after`.
    - `referrals`: `id`, `referrer_id` (FK), `referee_id` (FK), `status` (`PENDING` | `COMPLETED`), `reward_points`.
14. **`notifications`**
    - `id`, `user_id` (FK), `service_mode` (`AT_SALON` | `AT_HOME`), `category` (`ORDERS` | `PROMOTIONS` | `OTHERS`), `title`, `body`, `data_json` (JSON), `is_read` (TINYINT(1)).
15. **`support_tickets` & `safety_reports`**
    - `support_tickets`: `id`, `ticket_no`, `user_id` (FK), `booking_id` (FK NULL), `subject`, `description`, `status` (`OPEN` | `CLOSED`), `admin_response`.
    - `safety_reports`: `id`, `user_id` (FK), `booking_id` (FK NULL), `category`, `name`, `email`, `mobile`, `message`, `priority` (`CRITICAL`), `status` (`NEW` | `INVESTIGATING` | `RESOLVED`).
16. **`cms_pages`**
    - `id`, `slug` (UNIQUE), `title`, `content_html`, `version`, `updated_at`.

---

## 6. Phased Implementation Roadmap

### Phase 1 — Foundation, Auth & Location (Weeks 1–2)
- Initialize monorepo or twin repos: `barbar-mobile` (Ionic 8 + Angular) & `barbar-api` (Node.js + Express + TypeScript).
- Set up MySQL 8.0 database, migrations, seed data for serviceable zones, and Redis for OTP/rate limiting.
- Implement **Login/Sign Up** (10-digit mobile + SMS/WhatsApp OTP + Guest Mode), JWT refresh flow, and **Delete Account** flow.
- Implement **Select Location / Manage Addresses** with Google Places Autocomplete, GPS current location, and geo-fenced **Arriving Soon** vs. **Serviceable** home screen.

### Phase 2 — Core Catalog, Cart & Dual-Mode Booking (Weeks 3–5)
- Build **At Home** and **At the Salon** discovery tabs (categories, nearby salons, service menus, barber/stylist ratings).
- Implement **Appointment Slot Picker** with MySQL transactional locking to prevent double-booking.
- Build **Cart & Checkout** with Payment Gateway (Razorpay/Stripe) + Pay-at-Salon/Cash option.
- Implement **My Bookings** (Upcoming/Past, Reschedule, Cancel) and **4-digit Service OTP** verification.

### Phase 3 — Profile, Memberships, Loyalty & Support (Weeks 6–7)
- Build **My Profile Hub**, **Edit Profile** (avatar upload, DOB), and **Settings** (Reminder & Notification toggles).
- Build **Membership Plans** (explore, purchase, automatic discount calculation in cart).
- Build **Refer & Earn** + **Cash Points Wallet** (earn on completed bookings, redeem in cart).
- Build **Notifications Center** (At Salon / At Home × Orders / Promotions / Others) + FCM push notifications + scheduled reminder cron.
- Build **Support Tickets** (Open/Closed + Add Ticket), **Report a Safety Emergency**, and **CMS Legal Pages** (About Us, Privacy Policy, T&C).

### Phase 4 — Admin & Salon Partner Portal (Weeks 8–9)
- Angular web dashboard for Admin & Salon Owners to manage serviceable cities/zones, salons, barbers, services/pricing, bookings, safety emergency alerts, support tickets, and CMS pages.
- *(Optional Phase 4B)* **In-App Grooming Shop** (products, inventory, eCommerce orders redeemable with Cash Points, as referenced in `IMG_5588.PNG`).

### Phase 5 — QA, Hardening & App Store Release (Week 10)
- End-to-end testing on physical Android & iOS devices (Capacitor camera, GPS permissions, push notifications, safe-area insets).
- Security audit: OTP brute-force protection, JWT expiry, SQL injection prevention (parameterized queries), HTTPS/TLS, webhook signature validation.
- **Play Store & Apple App Store Compliance:**
  - Verify working in-app **Delete Account** flow (required by Apple & Google).
  - Verify **Guest Browsing** works before login (Apple App Store Guideline 5.1.1).
  - Configure Privacy Policy URL, App Icons, Splash Screens, Android `.aab` signing, and iOS Xcode Archive/TestFlight submission.

---

## 7. Next Steps

If you'd like to proceed with implementation in this workspace (`d:\Pravin-projects\barbar`), we can:
1. Scaffold the **`barbar-api`** (Node.js + Express + TypeScript + MySQL schema migrations) backend.
2. Scaffold the **`barbar-mobile`** (Ionic 8 + Angular + Capacitor) app with the 4-tab layout, Login/OTP, Location check, and Profile hub matching the reference screens.
3. Confirm your preferred **Payment Gateway** (e.g., Razorpay vs. Stripe), **OTP Provider** (e.g., MSG91 / Twilio / Meta WhatsApp), and whether to include the **In-App Shop** in MVP or Phase 2.
