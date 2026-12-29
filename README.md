# Barbar — Native Android (Kotlin + Jetpack Compose) + Node.js + MySQL

This workspace contains both the **Native Android app** and the **Node.js + Express + MySQL backend API** built from your reference design.

## Project Structure
- `barbar-api/` — Node.js + Express + TypeScript + MySQL 8.0 REST API (`sql/schema.sql`, `sql/seed.sql`)
- `barbar-android/` — Native Android app (Kotlin, Jetpack Compose, Material 3, Navigation Compose, Retrofit, Coroutines/StateFlow)
- `APPLICATION_PLAN.md` — Full architecture & screen mapping

## 1. Run the Node.js + MySQL Backend
```powershell
cd barbar-api
npm install
npm run dev
```
- Runs on `http://localhost:4010/api/v1` (Android Emulator connects automatically via `http://10.0.2.2:4010/api/v1/`).
- By default `USE_MOCK_DB=true` in `.env` so you can test immediately without MySQL running.
- To connect real **MySQL 8.0**:
  1. Run `mysql -u root -p < sql/schema.sql` and `mysql -u root -p < sql/seed.sql`.
  2. Update `DB_HOST`, `DB_USER`, `DB_PASSWORD`, and set `USE_MOCK_DB=false` in `barbar-api/.env`.

## 2. Run the Native Android App
1. Open `barbar-android/` in **Android Studio**.
2. Wait for Gradle sync to finish (configured for SDK 35 + Java 17).
3. Click **Run** on an Android Emulator or physical device.
4. Dev OTP for login is **`123456`** (SMS or WhatsApp), or tap **Continue as Guest**.
5. Tap the top location bar to switch between **Khadakpada (Arriving Soon)** and **Delhi / Noida (Live Services)**.
