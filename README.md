# SpendMoney

**SpendMoney** adalah aplikasi pencatatan keuangan (pengeluaran) berbasis **Android** yang dibangun dengan **Jetpack Compose**, **Material 3**, dan **Supabase (PostgreSQL)**. Aplikasi ini dirancang dengan arsitektur berlapis yang terstruktur serta tata letak adaptif (*Adaptive Layout*) agar nyaman digunakan di berbagai ukuran layar, mulai dari smartphone hingga tablet.

## Anggota Kelompok

| No | Nama | NIM |
|----|------|-----|
| 1 | Bintang Rangga Saputra | 241080200140 |
| 2 | Muchammad Fiqy Effendy | 241080200108 |

---

## Fitur Utama

- **Ringkasan & Riwayat Pengeluaran** — Menampilkan total pengeluaran secara otomatis beserta daftar riwayat transaksi lengkap dengan kategori, tanggal, dan nominal dalam format Rupiah.
- **Pencarian & Filter Kategori** — Memudahkan pencarian transaksi berdasarkan judul/catatan serta penyaringan berdasarkan kategori (*Makanan & Minuman, Tagihan, Hiburan, Transportasi, Belanja, Lainnya*).
- **Sinkronisasi Database Cloud (Supabase)** — Data transaksi dimuat, ditambahkan, dan dihapus secara *real-time* melalui database PostgreSQL di Supabase menggunakan REST API (`Postgrest`).
- **Tata Letak Adaptif (*Adaptive Layout*)** — Menyesuaikan navigasi dan susunan konten secara otomatis berdasarkan ukuran layar perangkat menggunakan Material 3 `WindowSizeClass`.
- **Tema Konsisten (*Sapphire Blue*)** — Mendukung mode terang (*Light Mode*) dan gelap (*Dark Mode*) dengan skema warna Material 3 yang seragam di seluruh komponen.

---

## Arsitektur & Struktur Proyek

Proyek ini memisahkan lapisan antarmuka (*UI*), navigasi, model data, dan sumber data (*Repository*) agar mudah dipelihara dan dikembangkan:

```text
app/src/main/java/com/example/spendmoney/
├── data/
│   ├── SupabaseClientProvider.kt   # Konfigurasi & inisialisasi client Supabase (Postgrest + JSON)
│   ├── TransactionData.kt          # Data referensi kategori & contoh data untuk Compose Preview
│   └── TransactionRepository.kt    # Pengelolaan CRUD transaksi ke database Supabase & state reaktif
├── model/
│   └── Transaction.kt              # Entitas data @Serializable Transaction & utilitas formatRupiah()
├── navigation/
│   └── AppNavigation.kt            # Pengaturan rute navigasi (NavHost) & penghubung UI ke Repository
├── ui/
│   ├── components/
│   │   ├── SummaryCard.kt          # Kartu ringkasan total pengeluaran
│   │   └── TransactionCard.kt      # Kartu item transaksi & pemetaan ikon kategori
│   ├── screens/
│   │   ├── HomeScreen.kt           # Layar utama (Beranda, Transaksi, Akun, Pengaturan)
│   │   ├── TransactionsScreen.kt   # Pencarian, filter kategori, & mode Two-Pane (Tablet)
│   │   ├── AddTransactionScreen.kt # Formulir tambah transaksi baru
│   │   ├── DetailTransactionScreen.kt # Rincian transaksi & aksi hapus
│   │   └── AccountScreen.kt        # Ringkasan akun, jumlah item, & batas anggaran
│   └── theme/
│       ├── Color.kt                # Palet warna Sapphire Blue (Light & Dark)
│       ├── Theme.kt                # Konfigurasi MaterialTheme & status bar edge-to-edge
│       └── Type.kt                 # Konfigurasi tipografi aplikasi
└── MainActivity.kt                 # Entry point, edge-to-edge, & perhitungan WindowSizeClass
```

### Alur Sistem (*Data Flow*)

1. `MainActivity` menghitung `WindowSizeClass` perangkat dan meneruskannya ke `AppNavigation`.
2. Saat aplikasi dijalankan, `AppNavigation` memicu `TransactionRepository.loadTransactions()` untuk mengambil daftar transaksi dari tabel `transactions` di Supabase.
3. Setiap perubahan data (tambah transaksi di `AddTransactionScreen` atau hapus transaksi di `DetailTransactionScreen` / panel kanan Tablet) dikirim secara *asynchronous* melalui Kotlin Coroutines (`Dispatchers.IO`) ke Supabase melalui `SupabaseClientProvider`.
4. Setelah berhasil di server, state `SnapshotStateList` di `TransactionRepository` diperbarui sehingga seluruh layar Compose otomatis melakukan rekomposisi (*recomposition*).

---

## Tata Letak Adaptif (*Adaptive Layout*)

Aplikasi memanfaatkan `WindowWidthSizeClass` untuk menyesuaikan tampilan pada layar **Compact** (Smartphone) maupun **Medium / Expanded** (Tablet & Landscape):

| Bagian | Smartphone (`Compact`) | Tablet / Landscape (`Medium` & `Expanded`) |
|--------|------------------------|--------------------------------------------|
| **Navigasi Utama** | `NavigationBar` di bagian bawah layar | `NavigationRail` di sisi kiri layar |
| **Tombol Tambah (FAB)** | Pojok kanan bawah (tab Beranda & Transaksi) | Bagian atas (`header`) `NavigationRail` |
| **Daftar Beranda** | 1 kolom vertikal (`LazyColumn`) | Grid 2 kolom (`LazyVerticalGrid`) |
| **Halaman Transaksi** | *Single-Pane* (daftar → halaman detail) | *Two-Pane* (daftar di kiri 48%, rincian di kanan 52%) |
| **Akun & Tambah Transaksi** | Susunan bertumpuk vertikal (1 kolom) | Susunan berdampingan (2 kolom) |

---

## Integrasi Database Supabase

### Skema Tabel (`public.transactions`)

Aplikasi terhubung ke tabel `transactions` pada PostgreSQL Supabase dengan struktur sebagai berikut:

```sql
create table public.transactions (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  category text not null,
  amount double precision not null default 0,
  date text not null,
  notes text not null default '',
  created_at timestamptz not null default now()
);

alter table public.transactions enable row level security;

create policy "Allow public CRUD for demo"
on public.transactions
for all
to anon
using (true)
with check (true);
```

### Operasi Database di `TransactionRepository`

- **Read (`SELECT`)**: Mengambil seluruh baris dari tabel `transactions` diurutkan berdasarkan `created_at` terbaru (`Order.DESCENDING`).
- **Create (`INSERT`)**: Mengirim objek transaksi baru tanpa `id` (UUID dibuat otomatis oleh PostgreSQL), lalu mengembalikan baris hasil insert untuk langsung ditampilkan di UI.
- **Delete (`DELETE`)**: Menghapus baris berdasarkan kecocokan kolom `id`, lalu memperbarui state lokal secara sinkron.

### Keamanan Kredensial

Kredensial Supabase (`SUPABASE_URL` dan `SUPABASE_ANON_KEY`) **tidak ditulis langsung di dalam source code**, melainkan disimpan di file `local.properties` (yang dikecualikan oleh `.gitignore`) dan disuntikkan saat kompilasi melalui `BuildConfig`.

---

## Teknologi yang Digunakan

| Komponen | Teknologi / Library |
|----------|---------------------|
| Bahasa Pemrograman | Kotlin (`2.2.10`) |
| Antarmuka (UI) | Jetpack Compose & Material 3 |
| Desain Adaptif | Material 3 `WindowSizeClass` |
| Navigasi | Jetpack Navigation Compose |
| Database & Backend | Supabase PostgreSQL (`supabase-kt:postgrest-kt`) |
| HTTP Client | Ktor Client Android (`ktor-client-android`) |
| Serialisasi JSON | Kotlinx Serialization JSON |
| Konkurensi | Kotlin Coroutines |

---

## Cara Menjalankan Proyek

1. **Clone repository ini** dan buka di **Android Studio**.
2. **Siapkan database Supabase**:
   - Buat proyek di [Supabase](https://supabase.com).
   - Jalankan skrip SQL pada bagian [Skema Tabel](#skema-tabel-publictransactions) melalui menu **SQL Editor**.
3. **Konfigurasi `local.properties`**:
   Tambahkan kredensial proyek Supabase kamu pada file `local.properties` di root proyek:
   ```properties
   SUPABASE_URL=https://<project-ref>.supabase.co
   SUPABASE_ANON_KEY=<your-supabase-publishable-key>
   ```
4. **Sync & Run**:
   - Lakukan **Gradle Sync** di Android Studio.
   - Jalankan aplikasi pada emulator atau perangkat Android yang terhubung ke internet (izin `INTERNET` sudah dikonfigurasi di `AndroidManifest.xml`).
