# OnlineService Backend (Node.js + Express + MySQL)

Backend RESTful API untuk aplikasi Android **OnlineService** (Modul 11 & Modul 12).

## Persiapan Database MySQL

1. Jalankan layanan MySQL (misal melalui Laragon / XAMPP).
2. Import skema database dari `database.sql`:
   ```sql
   SOURCE d:/OnlineService/backend/database.sql;
   ```
3. Salin `.env.example` menjadi `.env` dan sesuaikan kredensial MySQL bila diperlukan:
   ```env
   PORT=3000
   DB_HOST=localhost
   DB_PORT=3306
   DB_USER=root
   DB_PASSWORD=
   DB_NAME=db_jasa_online
   ```

## Menjalankan Server

```bash
cd d:\OnlineService\backend
npm install
npm start
```

Server akan berjalan pada `http://localhost:3000`.

## Konfigurasi Base URL pada Aplikasi Android

Pada `app/src/main/java/com/example/onlineservice/helpers/Config.kt`:
- **Android Emulator**: `http://10.0.2.2:3000/` (sudah dikonfigurasi sebagai default).
- **Perangkat Fisik (HP Android di Wi-Fi yang sama)**: ganti `BASE_URL` menjadi `http://<IP_KOMPUTER>:3000/`.
