# TernakKU (UCP2PAM_0188)

Aplikasi manajemen katalog peternakan **TernakKU** menggunakan Kotlin Jetpack Compose (MVVM + Navigation Compose) yang terintegrasi dengan RESTful API Node.js/Express + MySQL/MariaDB dan keamanan JWT (2 layer: authentication & authorization).

## Struktur Branch
- **`main`**: source code Kotlin Android Mobile App.
- **`backend`**: source code RESTful API (`ternak-be`, Node.js/Express + Sequelize + MySQL).

## Arsitektur Kotlin (`main`)
- `data/model`: DTO (`AuthModels`, `HewanModels`), `ApiResult`, `ApiErrorParser`.
- `data/local`: `TokenManager` (DataStore Preferences untuk sesi JWT + event `sessionExpiredFlow`).
- `data/remote`: `ApiService` (Retrofit), `AuthInterceptor` (otomatis sisip `Bearer <token>` & auto-logout pada `401`/`403` route terproteksi), `RetrofitClient`.
- `data/repository`: `AuthRepository`, `HewanRepository` (CRUDS + fallback filter lokal).
- `di`: `AppContainer` (manual dependency injection via `TernakApplication`).
- `ui/theme` & `ui/components`: palet hangat bumi (light & dark mode dengan toggle), `TernakWordmark`, `StatusStamp`, `FeedbackBanner`.
- `ui/auth`, `ui/home`, `ui/hewan`, `ui/navigation`: layar `Login`, `Register`, `Home` (katalog + search + filter status + pull-to-refresh), `HewanDetail` (+ konfirmasi hapus), `HewanForm` (tambah/edit + `DatePickerDialog`), serta `TernakNavGraph` (auth gate JWT & sinkronisasi `savedStateHandle`).

## Cara Menjalankan

### 1. Backend (`branch: backend`)
```bash
git clone -b backend https://github.com/Terabyte-gh/UCP2PAM_0188.git ternak-be
cd ternak-be
cp .env.example .env   # sesuaikan DB_NAME, DB_USER, DB_PASSWORD, JWT_SECRET
npm install
npm start              # server berjalan di port 3000 & otomatis sequelize.sync()
```
Cek status server & database:
```bash
curl http://127.0.0.1:3000/health
```

### 2. Android App (`branch: main`)
- Default `BASE_URL` di `app/build.gradle.kts` adalah `http://10.0.2.2:3000/api/v1/` (untuk Android Emulator).
- Untuk **HP fisik via USB**, jalankan `adb reverse tcp:3000 tcp:3000` dan ubah `BASE_URL` menjadi `http://127.0.0.1:3000/api/v1/` (atau gunakan IP LAN laptop).
- Pada **Android 17 (API 37+)**, tekan **Allow / Izinkan** saat aplikasi meminta izin `ACCESS_LOCAL_NETWORK` agar koneksi ke server lokal tidak diblokir OS.

## Endpoint API (`/api/v1`)
- `GET /health`: status server & koneksi database.
- `POST /api/v1/auth/register`: registrasi akun (`username`, `email`, `password`).
- `POST /api/v1/auth/login`: login dan menerima token JWT (`email`, `password`).
- `GET /api/v1/hewan?search=&status=`: daftar katalog ternak + pencarian & filter *(JWT required)*.
- `GET /api/v1/hewan/:id`: detail hewan *(JWT required)*.
- `POST /api/v1/hewan`: tambah hewan *(JWT required)*.
- `PUT /api/v1/hewan/:id`: ubah data hewan *(JWT required)*.
- `DELETE /api/v1/hewan/:id`: hapus data hewan *(JWT required)*.

## Pengujian
- Backend: `npm test` (pada branch `backend`).
- Android: `./gradlew testDebugUnitTest assembleDebug`.
