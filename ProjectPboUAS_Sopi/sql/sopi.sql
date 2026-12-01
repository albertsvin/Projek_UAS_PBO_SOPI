-- ============================================================
-- SOPI - 11 tabel sesuai class diagram
-- Aman dijalankan ulang. Data pesanan lama akan terhapus,
-- data buyer, seller, metode, dan katalog (termasuk stok) tetap.
-- ============================================================

-- 1. Buang tabel pesanan versi lama (yang pakai array) dan tabel turunan
DROP TABLE IF EXISTS sopi_pakaian, sopi_sepatu, sopi_kacamata, sopi_kaoskaki, sopi_topi CASCADE;
DROP TABLE IF EXISTS sopi_penjualan_item CASCADE;
DROP TABLE IF EXISTS sopi_penjualan CASCADE;

-- 2. sopi_produk versi lama adalah katalog -> ganti nama jadi sopi_produk_katalog
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = 'public' AND table_name = 'sopi_produk'
                 AND column_name = 'jenis') THEN
        IF to_regclass('public.sopi_produk_katalog') IS NULL THEN
            ALTER TABLE sopi_produk RENAME TO sopi_produk_katalog;
        ELSE
            DROP TABLE sopi_produk CASCADE;
        END IF;
    ELSE
        DROP TABLE IF EXISTS sopi_produk CASCADE;  -- versi baru, dibuat ulang di bawah
    END IF;
END $$;

-- 3. Tabel dasar
CREATE TABLE IF NOT EXISTS sopi_seller (
    id          integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama_toko   varchar(60)  NOT NULL,
    alamat_toko varchar(100) NOT NULL,
    no_hp_toko  varchar(20)  NOT NULL,
    username    varchar(50)  NOT NULL UNIQUE,
    password    varchar(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS sopi_buyer (
    id         integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nama       varchar(60)  NOT NULL,
    kota       varchar(60)  NOT NULL,
    jalan      varchar(100) NOT NULL,
    kecamatan  varchar(60)  NOT NULL,
    rt         varchar(5)   NOT NULL,
    rw         varchar(5)   NOT NULL,
    kode_pos   char(5)      NOT NULL,
    no_hp      varchar(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS sopi_metode (
    id             integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jenis          varchar(30)  NOT NULL UNIQUE,
    biaya_layanan  numeric(12,0) NOT NULL
);

CREATE TABLE IF NOT EXISTS sopi_produk_katalog (
    id     integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    jenis  varchar(15) NOT NULL CHECK (jenis IN ('PAKAIAN','SEPATU','KACAMATA','KAOSKAKI','TOPI')),
    nama   varchar(60) NOT NULL UNIQUE,
    harga  numeric(12,0) NOT NULL CHECK (harga > 0),
    stok   integer NOT NULL DEFAULT 0 CHECK (stok >= 0)
);

-- 4. Penjualan dan Produk (item yang dibeli di sebuah penjualan)
CREATE TABLE sopi_penjualan (
    id          integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    no_pesanan  varchar(30) NOT NULL UNIQUE,
    tanggal     timestamp   NOT NULL,
    buyer_id    integer NOT NULL REFERENCES sopi_buyer (id),
    seller_id   integer NOT NULL REFERENCES sopi_seller (id),
    metode_id   integer NOT NULL REFERENCES sopi_metode (id)
);

CREATE TABLE sopi_produk (
    id            integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    penjualan_id  integer NOT NULL REFERENCES sopi_penjualan (id) ON DELETE CASCADE,
    katalog_id    integer NOT NULL REFERENCES sopi_produk_katalog (id),
    harga         numeric(12,0) NOT NULL CHECK (harga > 0),   -- harga saat dibeli
    kuantitas     integer NOT NULL CHECK (kuantitas > 0)
);

-- 5. Subclass Produk (satu tabel per subclass, id = id produk induknya)
CREATE TABLE sopi_pakaian (
    id             integer PRIMARY KEY REFERENCES sopi_produk (id) ON DELETE CASCADE,
    jenis_pakaian  varchar(30) NOT NULL,
    ukuran         varchar(10) NOT NULL
);

CREATE TABLE sopi_sepatu (
    id             integer PRIMARY KEY REFERENCES sopi_produk (id) ON DELETE CASCADE,
    ukuran_sepatu  integer NOT NULL
);

CREATE TABLE sopi_kacamata (
    id          integer PRIMARY KEY REFERENCES sopi_produk (id) ON DELETE CASCADE,
    warna       varchar(30) NOT NULL,
    tipe_lensa  varchar(30) NOT NULL
);

CREATE TABLE sopi_kaoskaki (
    id      integer PRIMARY KEY REFERENCES sopi_produk (id) ON DELETE CASCADE,
    warna   varchar(30) NOT NULL,
    ukuran  varchar(30) NOT NULL
);

CREATE TABLE sopi_topi (
    id          integer PRIMARY KEY REFERENCES sopi_produk (id) ON DELETE CASCADE,
    warna       varchar(30) NOT NULL,
    jenis_topi  varchar(30) NOT NULL
);

-- 6. Data awal (dilewati kalau sudah ada)
INSERT INTO sopi_seller (nama_toko, alamat_toko, no_hp_toko, username, password) VALUES
    ('Eagle Clothing', 'Jakarta', '081298765432', 'eagle',   'pbkdf2$120000$G+vqJ0zOCcHkIDg/8FXB9g==$lmTytwzZYj0FdnibXxJ00tdwY+i7cf8zlFtZ2YANapo='),
    ('Seller 2',       'Jakarta', '081200000002', 'seller2', 'pbkdf2$120000$nwISDw1DJAgkEDNAwdMr6Q==$BKVTkL3oDWoMpf6/L2Zo74eM3xdokIy7bIJciC3Lr0s='),
    ('Seller 3',       'Jakarta', '081200000003', 'seller3', 'pbkdf2$120000$+1X5oIMNod2yqTWNUuqbAA==$F8Ws+W91ghCBQDcLDjmzr22qZUiyBzqK+Ns3tQ0M+hQ=')
ON CONFLICT (username) DO NOTHING;

INSERT INTO sopi_metode (jenis, biaya_layanan) VALUES
    ('SopiPay', 1500),
    ('Cash',    0)
ON CONFLICT (jenis) DO NOTHING;

INSERT INTO sopi_produk_katalog (jenis, nama, harga, stok) VALUES
    ('PAKAIAN',  'Kaos I Love My Poodle', 60000, 100),
    ('SEPATU',   'Sepatu Kasual',         150000, 50),
    ('KACAMATA', 'Kacamata Fashion',      75000, 50),
    ('KAOSKAKI', 'Kaos Kaki Premium',     35000, 100),
    ('TOPI',     'Topi Polos Kekinian',   15000, 100)
ON CONFLICT (nama) DO NOTHING;

-- 7. Hak akses (ganti nama user kalau beda dengan di PostgreSQLConnection.java)
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO "Tristan Angello Gunawan";
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO "Tristan Angello Gunawan";
