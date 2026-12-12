# Sistem Manajemen Dapur Dimsum (`Kelompok1_3D_CRUD_dimsum`)

Aplikasi desktop berbasis **Java Swing** dan **MySQL/MariaDB (JDBC)** untuk mengelola operasional dapur produksi dimsum, mencakup manajemen data master (**Supplier**, **Bahan Baku**, dan **Produk Dimsum Matang**) serta transaksi **Permintaan Pengambilan Bahan Baku** berbasis hak akses peran (*Role-Based Access Control*).

---

## Daftar Isi

1. [Gambaran Umum & Teknologi](#-gambaran-umum--teknologi)
2. [Arsitektur & Struktur Proyek](#-arsitektur--struktur-proyek)
3. [Konsep Pemrograman Berorientasi Objek (PBO)](#-konsep-pemrograman-berorientasi-objek-pbo)
4. [Skema Database & ERD](#-skema-database--erd)
5. [Alur Kerja Aplikasi Secara Lengkap](#-alur-kerja-aplikasi-secara-lengkap)
   - [Alur Utama Aplikasi (End-to-End)](#1-alur-utama-aplikasi-end-to-end)
   - [Alur Inisialisasi Database Otomatis](#2-alur-inisialisasi-database-otomatis)
   - [Alur Login & Hak Akses (RBAC)](#3-alur-login--hak-akses-rbac)
   - [Alur CRUD Data Master](#4-alur-crud-data-master)
   - [Alur Transaksi Permintaan Bahan (ACID)](#5-alur-transaksi-permintaan-bahan-acid)
   - [Alur Live SQL Query Logger (Dynamic Proxy)](#6-alur-live-sql-query-logger-dynamic-proxy)
6. [Penjelasan Detail Setiap Fitur](#-penjelasan-detail-setiap-fitur)
7. [Data Awal & Akun Bawaan](#-data-awal--akun-bawaan)
8. [Cara Instalasi & Menjalankan Aplikasi](#-cara-instalasi--menjalankan-aplikasi)

---

## 1. Gambaran Umum & Teknologi

| Komponen | Keterangan |
| :--- | :--- |
| **Nama Proyek** | `Kelompok1_3D_CRUD_dimsum` (Sistem Manajemen Dapur Dimsum) |
| **Bahasa Pemrograman** | Java (JDK / Swing GUI) |
| **Pola Arsitektur** | Layered Architecture (View – DAO – Model – Config) |
| **Database** | MySQL / MariaDB (`db_crud_dimsum`) via JDBC (`DriverManager`) |
| **Tema Antarmuka** | *Solarized Dark* kustom (`UiTheme.java`) dengan Cross-Platform Look & Feel |
| **Peran Pengguna (Role)** | `Staff` (Pengelola Gudang/Master Data) dan `Koki` (Pengambil Bahan Dapur) |

---

## 2. Arsitektur & Struktur Proyek

Aplikasi dipisahkan menjadi 4 paket utama di dalam `src/pbo/dimsum/` ditambah berkas skrip SQL di `src/resources/`:

```text
src/
├── pbo/dimsum/
│   ├── app/
│   │   └── Main.java                  # Titik masuk aplikasi (Look & Feel + launch FormLogin)
│   ├── config/
│   │   ├── Koneksi.java               # Koneksi JDBC, auto-init database, & Dynamic Proxy SQL Logger
│   │   └── PenangananError.java       # Penanganan terpusat SQLException & dialog error
│   ├── dao/
│   │   ├── OperasiCRUD.java           # Interface generik operasi CRUD & cek duplikat
│   │   ├── UserDAO.java               # Autentikasi login user
│   │   ├── SupplierDAO.java           # Akses database tabel supplier
│   │   ├── BahanBakuDAO.java          # Akses database tabel bahan_baku
│   │   ├── DimsumDAO.java             # Akses database tabel dimsum
│   │   └── PermintaanDAO.java         # Generator ID transaksi, simpan transaksi atomik, & riwayat
│   ├── model/
│   │   ├── Entitas.java               # Abstract parent class untuk data master
│   │   ├── Supplier.java              # Model entitas Supplier (extends Entitas)
│   │   ├── BahanBaku.java             # Model entitas BahanBaku (extends Entitas)
│   │   ├── Dimsum.java                # Model entitas Dimsum (extends Entitas)
│   │   ├── User.java                  # Model akun karyawan & role
│   │   ├── PermintaanBahan.java       # Model header transaksi permintaan bahan
│   │   └── DetailPermintaan.java      # Model item detail transaksi permintaan bahan
│   └── view/
│       ├── FormLogin.java             # Jendela login pengguna
│       ├── FormMainMenu.java          # Jendela utama (Navigasi CardLayout, RBAC, Ringkasan)
│       ├── FormSupplier.java          # Panel CRUD Data Supplier
│       ├── FormBahanBaku.java         # Panel CRUD Data Bahan Baku
│       ├── FormDimsum.java            # Panel CRUD Data Dimsum Matang
│       ├── FormTransaksiBahan.java    # Panel Transaksi Permintaan Bahan & Riwayat
│       ├── UiTheme.java               # Palet warna Solarized Dark, font, & custom table renderer
│       ├── UiLayout.java              # Pembangun tata letak frame, form CRUD, dan form transaksi
│       └── UxHelper.java              # Utilitas UX (Enter binding, Marquee ComboBox, Live SQL Log)
└── resources/
    └── database.sql                   # Skema tabel & data awal (seed data) db_crud_dimsum
```

### Diagram Arsitektur Lapisan (*Layered Architecture*)

```mermaid
flowchart TB
    subgraph VIEW["Presentation Layer (pbo.dimsum.view)"]
        FL["FormLogin"]
        FM["FormMainMenu"]
        FS["FormSupplier"]
        FB["FormBahanBaku"]
        FD["FormDimsum"]
        FT["FormTransaksiBahan"]
        UI["UiTheme / UiLayout / UxHelper"]
    end

    subgraph DAO["Data Access Layer (pbo.dimsum.dao)"]
        IC["OperasiCRUD&lt;T&gt;"]
        UD["UserDAO"]
        SD["SupplierDAO"]
        BD["BahanBakuDAO"]
        DD["DimsumDAO"]
        PD["PermintaanDAO"]
    end

    subgraph MODEL["Domain Model Layer (pbo.dimsum.model)"]
        EN["Entitas (Abstract)"]
        MS["Supplier / BahanBaku / Dimsum"]
        MU["User / PermintaanBahan / DetailPermintaan"]
    end

    subgraph CONFIG["Infrastructure Layer (pbo.dimsum.config)"]
        KN["Koneksi + Dynamic Proxy Logger"]
        PE["PenangananError"]
        DB[("MySQL: db_crud_dimsum")]
    end

    VIEW --> DAO
    VIEW --> MODEL
    VIEW --> PE
    DAO --> MODEL
    DAO --> KN
    KN <--> DB
    KN -. "Real-time SQL Log" .-> UI
```

---

## 3. Konsep Pemrograman Berorientasi Objek (PBO)

Aplikasi ini menerapkan pilar utama PBO secara langsung di dalam kode:

1. **Abstraction & Inheritance (`Entitas`)**:
   - `Entitas` adalah *abstract class* yang menyimpan atribut umum `id` dan `nama` serta kontrak metode abstrak `getInfoRingkas()`.
   - Kelas `Supplier`, `BahanBaku`, dan `Dimsum` mewarisi (`extends`) kelas `Entitas`.
2. **Polymorphism**:
   - Setiap subclass meng-*override* `getInfoRingkas()` dengan format masing-masing:
     - `Supplier`: `Nama (No. Telp)`
     - `BahanBaku`: `Nama (Stok: X satuan)`
     - `Dimsum`: `Nama - Matang: X pcs`
   - Fitur **Ringkasan Data** di `FormMainMenu` mengumpulkan seluruh objek dari `SupplierDAO`, `BahanBakuDAO`, dan `DimsumDAO` ke dalam satu koleksi `List<Entitas>` lalu memanggil `entitas.getInfoRingkas()` secara polimorfik.
3. **Encapsulation**:
   - Atribut model dilindungi dengan modifier `private`/`protected` dan validasi pada *setter* (misal: `stokGudang >= 0`, `stokMatang >= 0`, dan `nama`/`username`/`password`/`namaKaryawan` tidak boleh `null` atau kosong).
4. **Interface & Generics (`OperasiCRUD<T>`)**:
   - Menyediakan kontrak standar `getAll()`, `search()`, `insert()`, `update()`, `delete()`, dan `isNamaSudahAda()` untuk seluruh DAO data master.

### Diagram Kelas (*Class Diagram*) Model & DAO

```mermaid
classDiagram
    class Entitas {
        <<abstract>>
        #int id
        #String nama
        +getId() int
        +setId(int id)
        +getNama() String
        +setNama(String nama)
        +getInfoRingkas()* String
    }

    class Supplier {
        -String noTelp
        -String alamat
        +getInfoRingkas() String
    }

    class BahanBaku {
        -int stokGudang
        -String satuan
        +setStokGudang(int stokGudang)
        +getInfoRingkas() String
        +toString() String
    }

    class Dimsum {
        -int stokMatang
        +setStokMatang(int stokMatang)
        +getInfoRingkas() String
    }

    class User {
        -int idUser
        -String username
        -String password
        -String namaKaryawan
        -String role
        +isStaff() boolean
    }

    class PermintaanBahan {
        -String idPermintaan
        -int idUser
        -Timestamp tglPermintaan
        -String status
    }

    class DetailPermintaan {
        -int idDetail
        -String idPermintaan
        -int idBahan
        -int jumlahDiambil
    }

    class OperasiCRUD~T~ {
        <<interface>>
        +getAll() List~T~
        +search(String keyword) List~T~
        +insert(T data) boolean
        +update(T data) boolean
        +delete(int id) boolean
        +isNamaSudahAda(String nama, int idKecuali) boolean
    }

    Entitas <|-- Supplier
    Entitas <|-- BahanBaku
    Entitas <|-- Dimsum

    OperasiCRUD <|.. SupplierDAO
    OperasiCRUD <|.. BahanBakuDAO
    OperasiCRUD <|.. DimsumDAO

    PermintaanBahan "1" *-- "many" DetailPermintaan
    User "1" --> "many" PermintaanBahan
    BahanBaku "1" --> "many" DetailPermintaan
```

---

## 4. Skema Database & ERD

Database bernama **`db_crud_dimsum`** memiliki **6 tabel** yang saling berelasi menggunakan engine `InnoDB` dengan charset `utf8mb4_unicode_ci`:

```mermaid
erDiagram
    USERS {
        int id_user PK
        varchar username UK
        varchar password
        varchar nama_karyawan
        enum role "Staff | Koki"
    }

    SUPPLIER {
        int id_supplier PK
        varchar nama_supplier
        varchar no_telp
        text alamat
    }

    BAHAN_BAKU {
        int id_bahan PK
        varchar nama_bahan
        int stok_gudang
        varchar satuan
    }

    DIMSUM {
        int id_dimsum PK
        varchar nama_dimsum
        int stok_matang
    }

    PERMINTAAN_BAHAN {
        varchar id_permintaan PK "TRX-yyyyMMdd-XXX"
        int id_user FK
        datetime tgl_permintaan
        enum status "Diproses | Selesai"
    }

    DETAIL_PERMINTAAN {
        int id_detail PK
        varchar id_permintaan FK
        int id_bahan FK
        int jumlah_diambil
    }

    USERS ||--o{ PERMINTAAN_BAHAN : "mengajukan (ON DELETE SET NULL)"
    PERMINTAAN_BAHAN ||--|{ DETAIL_PERMINTAAN : "memiliki (ON DELETE CASCADE)"
    BAHAN_BAKU ||--o{ DETAIL_PERMINTAAN : "diambil (RESTRICT)"
```

### Aturan Integritas Relasi (*Foreign Key Constraints*)
- `permintaan_bahan.id_user` $\rightarrow$ `users.id_user` menggunakan **`ON DELETE SET NULL`**: jika data pengguna dihapus, riwayat transaksi tetap tersimpan dan pada tampilan riwayat akan ditampilkan sebagai `"User Dihapus"`.
- `detail_permintaan.id_permintaan` $\rightarrow$ `permintaan_bahan.id_permintaan` menggunakan **`ON DELETE CASCADE`**: penghapusan header transaksi otomatis menghapus seluruh baris detailnya.
- `detail_permintaan.id_bahan` $\rightarrow$ `bahan_baku.id_bahan` menggunakan **`RESTRICT` (default)**: bahan baku yang sudah pernah masuk ke riwayat transaksi **tidak bisa dihapus** (memicu MySQL Error `1451` yang ditangani secara khusus di `FormBahanBaku`).

---

## 5. Alur Kerja Aplikasi Secara Lengkap

### 1. Alur Utama Aplikasi (End-to-End)

```mermaid
flowchart TD
    START(["Jalankan Main.java"]) --> LAF["Terapkan Cross-Platform Look & Feel + Tema Dark JOptionPane"]
    LAF --> LOGIN["Tampilkan FormLogin"]
    LOGIN --> INPUT["Input Username & Password"]
    INPUT --> VAL_EMPTY{"Input kosong?"}
    VAL_EMPTY -- Ya --> MSG_EMPTY["Tampilkan pesan wajib diisi"] --> INPUT
    VAL_EMPTY -- Tidak --> QUERY_LOGIN["UserDAO.login() memicu Koneksi.getConnection()"]
    QUERY_LOGIN --> CHECK_AUTH{"Kredensial valid?"}
    CHECK_AUTH -- Tidak --> MSG_FAIL["Tampilkan pesan Login Gagal"] --> INPUT
    CHECK_AUTH -- Ya --> MENU["Buka FormMainMenu(session) & Tutup FormLogin"]
    MENU --> RBAC{"Cek session.isStaff()"}

    RBAC -- "Ya (Role: Staff)" --> MODE_STAFF["Aktifkan: Supplier, Bahan Baku, Dimsum<br/>Nonaktifkan: Permintaan Bahan"]
    RBAC -- "Tidak (Role: Koki)" --> MODE_KOKI["Aktifkan: Permintaan Bahan<br/>Nonaktifkan: Supplier, Bahan Baku, Dimsum"]

    MODE_STAFF --> HOME["Tampilkan Kartu HOME (Placeholder)"]
    MODE_KOKI --> HOME

    HOME --> NAV{"Aksi Pengguna di MainMenu"}
    NAV -- "Klik Menu Master (Staff)" --> CRUD["Kelola Data Supplier / Bahan Baku / Dimsum"]
    NAV -- "Klik Permintaan Bahan (Koki)" --> TRX["Buat Transaksi Pengambilan Bahan / Lihat Riwayat"]
    NAV -- "Klik Ringkasan Data" --> RINGKAS["Tampilkan Dialog Ringkasan Polimorfik"]
    NAV -- "Klik Logout" --> LOGOUT["Tutup MainMenu & Kembali ke FormLogin"]

    CRUD --> HOME
    TRX --> HOME
    RINGKAS --> HOME
    LOGOUT --> LOGIN
```

---

### 2. Alur Inisialisasi Database Otomatis

Mekanisme ini berjalan otomatis pada pemanggilan `Koneksi.getConnection()` yang pertama kali selama aplikasi hidup (`isInitialized == false`), sehingga pengguna tidak perlu mengimpor SQL secara manual ke phpMyAdmin apabila server MySQL lokal sudah aktif.

```mermaid
flowchart TD
    A["Koneksi.getConnection() dipanggil"] --> B{"isInitialized == true?"}
    B -- Ya --> G["Buat koneksi ke jdbc:mysql://localhost:3306/db_crud_dimsum"]
    B -- Tidak --> C["Konek ke Host MySQL (tanpa nama DB)"]
    C --> D["Jalankan CREATE DATABASE IF NOT EXISTS db_crud_dimsum & USE db_crud_dimsum"]
    D --> E{"SHOW TABLES LIKE 'users' ada?"}
    E -- Ya --> F["Set isInitialized = true"]
    E -- Tidak --> H["Baca file /database.sql dari folder resources"]
    H --> I{"File ditemukan?"}
    I -- Tidak --> ERR["Cetak error ke stderr"] --> F
    I -- Ya --> J["Filter komentar (--, /*), START TRANSACTION, COMMIT"]
    J --> K["Pecah query per ';' dan eksekusi satu per satu"]
    K --> F
    F --> G
    G --> L["Bungkus Connection dengan Dynamic Proxy SQL Logger"]
    L --> M(["Kembalikan Connection ke pemanggil DAO"])
```

---

### 3. Alur Login & Hak Akses (RBAC)

```mermaid
sequenceDiagram
    actor U as Pengguna
    participant FL as FormLogin
    participant UD as UserDAO
    participant KN as Koneksi
    participant MM as FormMainMenu

    U->>FL: Isi Username & Tekan Enter
    FL->>FL: Fokus pindah otomatis ke field Password
    U->>FL: Isi Password & Tekan Enter / Klik LOGIN
    FL->>FL: Validasi input tidak kosong
    FL->>UD: login(username, password)
    UD->>KN: getConnection() + prepareStatement(SELECT users)
    KN-->>UD: ResultSet user
    alt User ditemukan
        UD-->>FL: Objek User (session)
        FL->>U: Dialog "Selamat datang, [namaKaryawan]"
        FL->>MM: new FormMainMenu(session).setVisible(true)
        FL->>FL: dispose()
        MM->>MM: Inisialisasi 4 panel & aturHakAkses() berdasarkan session.isStaff()
    else User tidak ditemukan
        UD-->>FL: null
        FL->>U: Dialog Error "Username atau Password salah."
    end
```

---

### 4. Alur CRUD Data Master

Alur berikut berlaku seragam pada **`FormSupplier`**, **`FormBahanBaku`**, dan **`FormDimsum`** melalui template `UiLayout.buildMasterCrudLayout(...)` dan antarmuka `OperasiCRUD<T>`.

```mermaid
flowchart TD
    OPEN["Panel Master Dibuka / Refresh"] --> LOAD["dao.getAll() -> isi JTable & update Label Jumlah"]
    LOAD --> ACT{"Pilih Aksi"}

    ACT -- "Isi Form & Klik Tambahkan" --> VAL1{"Input valid?"}
    VAL1 -- Tidak --> ERR1["Peringatan validasi"] --> LOAD
    VAL1 -- Ya --> DUP1{"dao.isNamaSudahAda(nama, 0)?"}
    DUP1 -- Ya --> WRN1["Dialog Data Duplikat"] --> LOAD
    DUP1 -- Tidak --> INS["dao.insert(data) -> Sukses"] --> RST["Bersihkan Form & Reload Tabel"]

    ACT -- "Klik Baris di JTable" --> FILL["Isi Form dari baris terpilih & Disable tombol Tambahkan"]

    FILL --> ACT2{"Aksi pada Data Terpilih"}
    ACT2 -- "Edit Form & Klik Ubah" --> VAL2{"Input valid?"}
    VAL2 -- Tidak --> FILL
    VAL2 -- Ya --> DUP2{"dao.isNamaSudahAda(nama, id)?"}
    DUP2 -- Ya --> WRN2["Dialog Data Duplikat"] --> FILL
    DUP2 -- Tidak --> UPD["dao.update(data) -> Sukses"] --> RST

    ACT2 -- "Klik Hapus" --> CONF{"Konfirmasi Hapus (YES/NO)?"}
    CONF -- Tidak --> FILL
    CONF -- Ya --> DEL["dao.delete(id)"]
    DEL --> FK{"Error Code 1451 (FK dipakai di transaksi)?"}
    FK -- Ya --> WRN_FK["Dialog Peringatan: Bahan sedang digunakan transaksi"] --> FILL
    FK -- Tidak --> RST

    ACT -- "Klik Bersihkan" --> RST
    ACT -- "Ketik Keyword + Enter / Klik Cari" --> SRCH{"Keyword kosong?"}
    SRCH -- Ya --> LOAD
    SRCH -- Tidak --> Q_SRCH["dao.search(keyword) -> update JTable & Label Jumlah"]
```

---

### 5. Alur Transaksi Permintaan Bahan (ACID)

Fitur ini hanya dapat diakses oleh role **Koki** dan menggunakan mekanisme transaksi database (*All-or-Nothing*) agar pemotongan stok gudang selalu sinkron dengan pencatatan detail transaksi.

```mermaid
flowchart TD
    INIT["Buka Menu Permintaan Bahan"] --> GEN["generateIdPermintaan(): TRX-yyyyMMdd-XXX"]
    GEN --> COMBO["Muat seluruh BahanBaku ke JComboBox (Marquee)"]
    COMBO --> ADD["Pilih Bahan, isi Jumlah Ambil, tekan Enter / Tambah ke Daftar"]

    ADD --> V_NUM{"Jumlah angka bulat > 0?"}
    V_NUM -- Tidak --> E_NUM["Pesan: Jumlah harus > 0"] --> ADD
    V_NUM -- Ya --> V_STOK{"Jumlah <= stokGudang?"}
    V_STOK -- Tidak --> E_STOK["Pesan: Stok gudang tidak mencukupi"] --> ADD
    V_STOK -- Ya --> CHECK_TBL{"Bahan sudah ada di tabel keranjang?"}

    CHECK_TBL -- Ya --> V_SUM{"jumlahLama + jumlah <= stokGudang?"}
    V_SUM -- Tidak --> E_SUM["Pesan: Total pengambilan melebihi stok"] --> ADD
    V_SUM -- Ya --> ACCUM["Akumulasi jumlah pada baris yang sama"]

    CHECK_TBL -- Tidak --> NEW_ROW["Tambah baris baru ke JTable & update Total item"]

    ACCUM --> READY{"Aksi Selanjutnya"}
    NEW_ROW --> READY
    READY -- "Pilih Baris + Hapus Baris" --> REM["Hapus baris & update Total item"] --> READY
    READY -- "Kosongkan Daftar" --> CLR["Reset keranjang ke 0 item"] --> READY
    READY -- "Riwayat Transaksi" --> HIST["Query JOIN Header & Detail -> tampilkan modal teks"] --> READY

    READY -- "Simpan Permintaan" --> V_CART{"Keranjang kosong?"}
    V_CART -- Ya --> E_CART["Pesan: Daftar permintaan masih kosong"] --> READY
    V_CART -- Tidak --> CONF_TRX{"Konfirmasi Simpan?"}
    CONF_TRX -- Tidak --> READY
    CONF_TRX -- Ya --> DB_TRX["setAutoCommit(false)"]

    DB_TRX --> INS_H["INSERT permintaan_bahan (status: Selesai, NOW())"]
    INS_H --> LOOP_D["Loop setiap item keranjang: UPDATE bahan_baku SET stok_gudang = stok_gudang - ? WHERE stok_gudang >= ?"]
    LOOP_D --> CHK_UPD{"Baris ter-update > 0?"}
    CHK_UPD -- Tidak --> ROLLBACK["Lempar SQLException -> conn.rollback()"] --> ERR_TRX["Tampilkan PenangananError"]
    CHK_UPD -- Ya --> INS_D["INSERT detail_permintaan"]
    INS_D --> MORE{"Masih ada item berikutnya?"}
    MORE -- Ya --> LOOP_D
    MORE -- Tidak --> COMMIT["conn.commit() & setAutoCommit(true)"]
    COMMIT --> DONE["Dialog Sukses -> Bersihkan Keranjang -> refreshData()"]
```

---

### 6. Alur Live SQL Query Logger (Dynamic Proxy)

Setiap kali form dibuka, tombol diklik, atau data dicari, panel kanan atas (*Live SQL Query Log*) otomatis menampilkan SQL yang dieksekusi beserta parameter inputnya.

```mermaid
sequenceDiagram
    participant DAO as Kelas DAO
    participant KN as Koneksi (Proxy Connection)
    participant PS as Proxy PreparedStatement
    participant DB as MySQL Server
    participant UX as UxHelper (SHARED_QUERY_LOG)

    DAO->>KN: conn.prepareStatement(sql)
    KN->>DB: Siapkan PreparedStatement asli
    KN-->>DAO: Kembalikan Proxy PreparedStatement
    DAO->>PS: ps.setString(1, value) / ps.setInt(...)
    PS->>PS: Simpan parameter ke TreeMap (Index, Value)
    DAO->>PS: ps.executeQuery() / ps.executeUpdate()
    PS->>UX: Kirim "[HH:mm:ss] SQL | Params: [...]" via SwingUtilities.invokeLater
    UX->>UX: Sisipkan di indeks 0 (maksimal 50 log) -> JList ter-update
    PS->>DB: Eksekusi query ke database
    DB-->>DAO: Kembalikan ResultSet / row count
```

---

## 6. Penjelasan Detail Setiap Fitur

### A. Autentikasi & Manajemen Sesi (`FormLogin` & `User`)
- **Validasi Login**: Memastikan field `Username` dan `Password` tidak kosong sebelum melakukan query ke tabel `users`.
- **Alur Keyboard (*Enter Flow*)**: Menekan `Enter` pada kolom Username otomatis memindahkan kursor ke kolom Password; menekan `Enter` pada kolom Password otomatis memicu tombol `LOGIN` (juga terdaftar sebagai *default button* frame).
- **Pembatasan Hak Akses (RBAC)**:
  - **Staff** (`role = "Staff"`): Mendapatkan akses penuh ke menu **Data Supplier**, **Data Bahan Baku**, dan **Data Dimsum**. Tombol **Permintaan Bahan** dinonaktifkan dengan tooltip *"Menu ini khusus untuk role Koki"*.
  - **Koki** (`role = "Koki"`): Mendapatkan akses penuh ke menu **Permintaan Bahan**. Tiga tombol Data Master dinonaktifkan dengan tooltip *"Menu ini khusus untuk role Staff"*.
  - **Logout**: Menghancurkan frame `FormMainMenu` (`dispose()`) dan membuka kembali `FormLogin` baru sehingga sesi pengguna dibersihkan sepenuhnya.

### B. Navigasi Utama & Toggle Menu (`FormMainMenu`)
- Menggunakan `CardLayout` dengan 5 kartu: `"HOME"`, `"SUPPLIER"`, `"BAHAN"`, `"DIMSUM"`, dan `"TRANSAKSI"`.
- **Perilaku Toggle**: Mengklik menu yang sedang aktif akan menutup panel form tersebut dan mengembalikan area tengah ke tampilan awal `"HOME"`.
- **Auto-Refresh Saat Pindah Menu**: Setiap kali menu dibuka, `refreshData()` otomatis dipanggil untuk menarik data terbaru dari database dan membersihkan status form/keranjang agar selalu sinkron.

### C. Manajemen Data Supplier (`FormSupplier`)
- **Kolom Data**: `ID Supplier (Otomatis/Read-only)`, `Nama Supplier`, `No. Telepon`, dan `Alamat`.
- **Validasi**: Nama supplier dan nomor telepon wajib diisi (`Alamat` opsional). Pengecekan duplikat nama dilakukan dengan `LOWER(TRIM(nama_supplier))` sehingga perbedaan huruf besar/kecil atau spasi di ujung kata tetap terdeteksi sebagai duplikat.
- **Pencarian Multi-Kolom**: Pencarian (`Cari` atau tekan `Enter`) mencocokkan kata kunci terhadap `nama_supplier` **atau** `alamat` menggunakan operator `LIKE %keyword%`.

### D. Manajemen Data Bahan Baku (`FormBahanBaku`)
- **Kolom Data**: `ID Bahan (Otomatis)`, `Nama Bahan`, `Stok Gudang`, dan `Satuan` (pilihan combo box: `kg`, `pcs`, `gram`, `liter`, `bungkus`).
- **Validasi**: Nama bahan wajib diisi, stok gudang harus berupa bilangan bulat $\ge 0$, dan nama bahan tidak boleh duplikat.
- **Peringatan Visual Stok Menipis**: Melalui `UiTheme.styleTable()`, setiap sel pada kolom `Stok Gudang` yang bernilai **$\le 5$** otomatis ditampilkan dengan warna teks **merah (`#DC322F`) dan huruf tebal**.
- **Proteksi Penghapusan (Foreign Key Guard)**: Jika pengguna mencoba menghapus bahan yang sudah tercatat pada riwayat transaksi `detail_permintaan`, database akan mengembalikan SQL Error Code `1451`. Aplikasi menangkap kode ini dan menampilkan dialog peringatan bahwa bahan sedang digunakan dalam transaksi, alih-alih mengalami crash.

### E. Manajemen Data Dimsum Matang (`FormDimsum`)
- **Kolom Data**: `ID Dimsum (Otomatis)`, `Nama Dimsum`, dan `Stok Matang (pcs)`.
- **Validasi**: Nama dimsum wajib diisi, tidak boleh duplikat, dan stok matang harus berupa angka $\ge 0$.
- **Peringatan Stok**: Sama seperti Bahan Baku, kolom `Stok Matang (pcs)` juga mendapat perataan kanan dan highlight merah apabila stok $\le 5$.

### F. Transaksi Permintaan Bahan Baku (`FormTransaksiBahan`)
- **Penomoran Otomatis (`generateIdPermintaan`)**: Menghasilkan kode transaksi harian berformat `TRX-yyyyMMdd-XXX` (contoh: `TRX-20261124-001`). Sistem membaca ID terakhir pada tanggal hari ini dan menambahkan nomor urut +1 secara otomatis.
- **Identitas Petugas Otomatis**: Field `Petugas` otomatis terisi dari sesi login (`Nama Karyawan (Role)`) dan dikunci (*read-only*).
- **Dropdown Bahan Baku dengan Teks Berjalan (*Marquee ComboBox*)**: Menggunakan `BahanBaku.toString()` yang menampilkan `Nama Bahan (Stok: X satuan)`. Jika panjang teks melebihi 28 karakter, `UxHelper.enableComboMarquee()` menjalankan animasi teks bergulir setiap 180 ms saat popup dropdown tertutup, disertai *tooltip* teks lengkap.
- **Keranjang Sementara & Penggabungan Item**:
  - Menekan `Enter` di kolom `Jumlah Ambil` langsung menambahkan item ke tabel keranjang.
  - Jika Koki menambahkan bahan yang sama lebih dari satu kali ke dalam satu transaksi, aplikasi menggabungkan baris tersebut dan menjumlahkan kuantitasnya, selama totalnya tidak melebihi `stokGudang`.
- **Simpan Transaksi Atomik**: Menulis header ke `permintaan_bahan` (status otomatis `"Selesai"`), memotong `stok_gudang` di `bahan_baku` dengan syarat `stok_gudang >= jumlah`, dan menyisipkan rincian ke `detail_permintaan` dalam satu transaksi JDBC (`commit`/`rollback`).
- **Riwayat Transaksi**: Menampilkan seluruh histori transaksi dari yang terbaru ke terlama (`ORDER BY tgl_permintaan DESC`), lengkap dengan ID transaksi, nama petugas, timestamp, status, serta daftar item bahan dan satuannya.

### G. Ringkasan Data Polimorfik (`FormMainMenu`)
- Tombol **Ringkasan Data** di pojok kanan bawah menggabungkan seluruh data `Supplier`, `BahanBaku`, dan `Dimsum` dari database ke dalam satu `List<Entitas>`.
- Hasil ringkasan ditampilkan di dalam modal `JOptionPane` menggunakan area teks monospace (`Consolas`) dengan memanggil `getInfoRingkas()` dari setiap objek.

### H. Panel Live SQL Query Log (`UxHelper.createSqlLogPanel`)
- Ditampilkan di sebelah kanan formulir pada seluruh panel Master CRUD dan Transaksi.
- Mencatat maksimal **50 query SQL terakhir** (terbaru di paling atas) lengkap dengan timestamp eksekusi dan daftar nilai parameter `?` pada `PreparedStatement`.
- Dilengkapi tombol **Bersihkan Log** untuk mengosongkan daftar log secara instan.

### I. Standarisasi Tabel & Keamanan Input (`UxHelper` & `UiTheme`)
- **Tabel Terkunci (`lockTableEditing`)**: Seluruh `JTable` disetel menjadi *read-only* (`setDefaultEditor(Object.class, null)`), hanya mendukung seleksi satu baris (`SINGLE_SELECTION`), dengan lebar kolom ID yang proporsional (`65–95 px`).
- **Perataan Kolom Otomatis**: Kolom yang mengandung kata `"stok"` atau `"jumlah"` diratakan ke **kanan** (`SwingConstants.RIGHT`), sedangkan kolom teks diratakan ke **kiri**.
- **Mode Edit Otomatis pada Form Master**: Saat baris tabel diklik, tombol `Tambahkan` otomatis dinonaktifkan agar pengguna tidak tidak sengaja menduplikasi data saat bermaksud menekan `Ubah` atau `Hapus`.

---

## 7. Data Awal & Akun Bawaan

Skrip `src/resources/database.sql` menyediakan data awal berikut:

### Akun Pengguna (`users`)
| Username | Password | Nama Karyawan | Role | Akses Menu |
| :--- | :--- | :--- | :--- | :--- |
| `staff1` | `admin123` | Siti (Gudang) | `Staff` | Data Supplier, Data Bahan Baku, Data Dimsum, Ringkasan |
| `chef_cj` | `koki123` | Ucok (Dapur) | `Koki` | Permintaan Bahan, Riwayat Transaksi, Ringkasan |

### Data Master & Transaksi Awal
- **Supplier (2 data)**: `PT Segar Jaya Unggas`, `CV Lautan Udang Lampung`.
- **Bahan Baku (4 data)**: `Daging Ayam Fillet` (50 kg), `Udang Kupas` (3 kg — *ditandai merah karena stok $\le 5$*), `Kulit Pangsit Dimsum` (7263 pcs), `Tepung Sagu` (30 kg).
- **Dimsum (3 data)**: `Siomay Ayam Udang` (120 pcs), `Hakau Udang` (80 pcs), `Lumpia Kulit Tahu` (150 pcs).
- **Riwayat Transaksi (1 data)**: `TRX-20261124-001` oleh `Siti (Gudang)` dengan 2 item detail (`Udang Kupas` 22 kg dan `Kulit Pangsit Dimsum` 892 pcs).

---

## 8. Cara Instalasi & Menjalankan Aplikasi

1. **Prasyarat**:
   - Java Development Kit (JDK 17 atau lebih baru disarankan karena menggunakan *pattern matching for `instanceof`* seperti `fields[i] instanceof JTextField tf` dan `value instanceof Number num`).
   - MySQL / MariaDB Server (misalnya melalui XAMPP / Laragon) berjalan pada `localhost:3306`.
   - Library **MySQL Connector/J** (`.jar`) ditambahkan ke *Libraries/Classpath* proyek (NetBeans).
2. **Konfigurasi Koneksi**:
   - Pengaturan bawaan di `Koneksi.java`:
     - Host: `jdbc:mysql://localhost:3306/`
     - Database: `db_crud_dimsum`
     - Username: `root`
     - Password: `""` *(kosong)*
3. **Inisialisasi Database**:
   - Nyalakan layanan MySQL. Anda dapat membiarkan aplikasi membuat database & tabel secara otomatis dari `src/resources/database.sql` saat pertama kali login, atau mengimpor `database.sql` secara manual ke phpMyAdmin.
4. **Jalankan Aplikasi**:
   - Jalankan kelas utama `pbo.dimsum.app.Main` dari NetBeans atau IDE Java Anda, lalu login menggunakan salah satu akun pada tabel di atas.
