USE barbar_db;

INSERT IGNORE INTO serviceable_zones (id, city_name, state, center_lat, center_lng, radius_km) VALUES
  (1, 'Delhi', 'Delhi', 28.6139, 77.2090, 30.00),
  (2, 'Noida', 'Uttar Pradesh', 28.5355, 77.3910, 25.00),
  (3, 'Gurugram', 'Haryana', 28.4595, 77.0266, 25.00),
  (4, 'Faridabad', 'Haryana', 28.4089, 77.3178, 20.00),
  (5, 'Ghaziabad', 'Uttar Pradesh', 28.6692, 77.4538, 20.00);

INSERT IGNORE INTO service_categories (id, name, icon_name, sort_order) VALUES
  (1, 'Haircut & Styling', 'cut', 1),
  (2, 'Beard & Shave', 'face', 2),
  (3, 'Facial & Cleanup', 'spa', 3),
  (4, 'Head Massage', 'self_improvement', 4),
  (5, 'Hair Color', 'palette', 5);

INSERT IGNORE INTO services (id, category_id, name, description, duration_mins, base_price, member_price, service_mode) VALUES
  (1, 1, 'Classic Haircut', 'Precision haircut with wash & styling finish', 30, 299.00, 239.00, 'BOTH'),
  (2, 1, 'Executive Fade & Style', 'Skin fade / taper with blow dry & serum', 45, 449.00, 349.00, 'BOTH'),
  (3, 2, 'Beard Trim & Shape', 'Hot towel beard shaping & neckline cleanup', 20, 199.00, 159.00, 'BOTH'),
  (4, 2, 'Royal Shave Ritual', 'Rich lather shave with aftershave balm', 30, 299.00, 239.00, 'AT_HOME'),
  (5, 3, 'Charcoal Detox Facial', 'Deep pore cleansing charcoal mask & scrub', 45, 799.00, 629.00, 'BOTH'),
  (6, 4, 'Relaxing Champi Massage', '20-min stress-relief warm oil head massage', 25, 249.00, 199.00, 'AT_HOME'),
  (7, 5, 'Ammonia-Free Hair Color', 'Natural black/brown root & full coverage', 60, 899.00, 719.00, 'AT_SALON');

INSERT IGNORE INTO salons (id, zone_id, name, gender_type, address, city, lat, lng, rating_avg, review_count) VALUES
  (1, 1, 'Barbar Studio — Connaught Place', 'UNISEX', 'Block B, Inner Circle, Connaught Place, New Delhi', 'Delhi', 28.6315, 77.2167, 4.8, 420),
  (2, 2, 'The Grooming Lounge — Sector 18', 'MEN', 'G-14, Sector 18 Market, Noida', 'Noida', 28.5708, 77.3260, 4.7, 285),
  (3, 3, 'Barbar Crown Salon — CyberHub', 'UNISEX', 'Tower 8B, DLF Cyber City, Gurugram', 'Gurugram', 28.4949, 77.0895, 4.9, 510),
  (4, 1, 'Urban Cuts & Spa — Hauz Khas', 'UNISEX', 'Main Market, Hauz Khas, New Delhi', 'Delhi', 28.5494, 77.2001, 4.6, 198);

INSERT IGNORE INTO membership_plans (id, name, tagline, price, duration_days, at_home_discount_pct, at_salon_discount_pct) VALUES
  (1, 'Barbar Plus (3 Months)', 'Save 15% At Home & 20% At the Salon on every booking', 299.00, 90, 15, 20),
  (2, 'Barbar Pro (12 Months)', 'Maximum savings + priority slots + 2x Cash Points', 799.00, 365, 20, 25);

INSERT IGNORE INTO cms_pages (slug, title, content) VALUES
  ('about-us', 'About Us', 'Barbar is a mobile-first grooming and wellness platform offering seamless At-Home and At-the-Salon bookings. Book verified stylists, earn Cash Points on every booking, and enjoy transparent pricing with OTP-verified appointments.'),
  ('privacy-policy', 'Privacy Policy', 'We respect your privacy and collect only the personal data necessary to provide salon and at-home grooming services, including your mobile number, saved addresses, and booking history. You can permanently delete your account at any time from Security Settings.'),
  ('terms-and-conditions', 'Terms & Conditions', 'By using Barbar, you agree to book appointment slots in good faith. Every confirmed booking includes a 4-digit Service OTP for appointment verification. Cancellations made at least 2 hours before the slot are eligible for a full refund.');
