# proyek-pasien-management

## Koneksi PostgreSQL

Untuk menjalankan dari VS Code, buka folder `monitor pasien`. Salin
`.env.example` menjadi `.env` jika belum ada. Isi `PMS_DB_PASSWORD=` dengan
kata sandi PostgreSQL lokal di sebelah kanan tanda sama dengan. Gunakan
petik tunggal jika kata sandi mengandung `#`. Simpan lalu klik Run di
`Main.java`. Git mengabaikan `.env`. Biarkan `.env.example` kosong setelah
tanda sama dengan. Skrip PowerShell juga membaca `.env` jika variabel
password belum diatur di terminal.

Dari folder `monitor pasien`, jalankan perintah berikut di PowerShell.

```powershell
powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\jalankan-pasien.ps1
```

Skrip mengompilasi aplikasi dan membuka jendela login. Tambahkan `-CekDatabase`
untuk menguji koneksi. Jika pengaturan belum diisi, skrip menggunakan
`localhost:5432/db_manajemen_sistem`, pengguna `postgres`, dan meminta kata sandi.

Gunakan host, port, dan nama database dari server PostgreSQL yang dipakai tim.
Di PowerShell, isi pengaturan berikut sebelum menjalankan aplikasi.

```powershell
$env:PMS_DB_URL = 'jdbc:postgresql://localhost:5432/db_manajemen_sistem'
$env:PMS_DB_USER = 'postgres'
$env:PMS_DB_PASSWORD = (New-Object System.Net.NetworkCredential('', (Read-Host 'Kata sandi PostgreSQL' -AsSecureString))).Password
```

Dari folder `manajemen_pasien`, kompilasi dan uji koneksi dengan Maven. Driver
JDBC juga tersedia di `src/main/java/com/pms/config` untuk menjalankan langsung
dengan classpath Java.

```powershell
mvn compile
java -cp 'target/classes;src/main/java/com/pms/config/postgresql-42.7.15.jar' com.pms.Main --cek-database
```

Jalankan perintah Java tanpa `--cek-database` dari terminal PowerShell yang sama
untuk membuka tampilan aplikasi. Variabel `$env:` yang diisi di terminal hanya
tersedia untuk proses yang diluncurkan dari terminal itu.
Kode yang memerlukan database dapat memanggil `DatabaseConnection.getConnection()`.

## Akun login aplikasi

Login membaca tabel `users` di PostgreSQL. Pilihan di layar harus sesuai dengan
kolom `role` (`perawat` atau `dokter`). Kolom `password` menyimpan hash
PBKDF2-SHA256. Akun lama dengan kata sandi polos perlu diberi hash baru.

Dari folder `monitor pasien`, buat hash di terminal PowerShell:

```powershell
java 'manajemen_pasien/src/main/java/com/pms/util/PasswordUtil.java'
```

Simpan hasilnya melalui editor SQL dengan akun PostgreSQL yang berwenang.
Untuk akun baru, sesuaikan username, role, dan hash pada contoh berikut.
Untuk akun dokter, isi juga `id_dokter` dengan ID dokter yang sudah ada.

```sql
INSERT INTO users (username, password, role)
VALUES ('username_baru', 'HASH_DARI_TERMINAL', 'perawat');

-- Untuk mereset kata sandi akun yang sudah ada:
UPDATE users SET password = 'HASH_DARI_TERMINAL' WHERE username = 'username_lama';
```

## Hak akses aplikasi

| Halaman | Dokter | Perawat |
| --- | --- | --- |
| Dashboard, Profil Pasien, Profil Dokter | Lihat | Lihat |
| Pasien, Dokter, Riwayat Pasien | Lihat, tambah, ubah, hapus | Lihat, tambah, ubah, hapus |
| Jadwal dan Shift Dokter | Lihat, tambah, ubah, hapus | Lihat |

Operasi hapus oleh perawat juga ditolak jika penghapusan pasien atau dokter
akan ikut menghapus jadwal atau shift. Hak akses ini berlaku saat penggunaan
aplikasi. Hak akses untuk koneksi SQL langsung mengikuti akun PostgreSQL.

Pada skema dengan `riwayat_pasien.id_dokter NOT NULL`, PostgreSQL menolak
penghapusan dokter yang masih dirujuk riwayat. Jika tim ingin menyimpan riwayat
setelah dokter dihapus, pemilik database dapat menyelaraskan kolom tersebut
dengan foreign key `ON DELETE SET NULL`:

```sql
ALTER TABLE riwayat_pasien ALTER COLUMN id_dokter DROP NOT NULL;
```
