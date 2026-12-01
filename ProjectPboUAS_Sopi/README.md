# SopiFX - Penjualan Online (JavaFX + PostgreSQL)

Lanjutan dari project "Penjualan Online" (console, SOPI Indonesia) menjadi aplikasi JavaFX
dengan database PostgreSQL, login, dan dashboard bertema oren.

## Fitur
- Login seller (data dari tabel `sopi_seller`).
- Dashboard: sidebar + tab (Penjualan, Kelola Buyer, Kelola Seller, Katalog Produk, Item Terjual, Metode Pembayaran).
- Penjualan: tab **Buat Pesanan** (pilih buyer, tambah produk dengan variasinya, batas 30 barang per jenis produk
  dan 100 barang per transaksi, ongkir otomatis, biaya layanan, invoice) dan tab **Riwayat Pesanan**
  (cetak ulang invoice, hapus pesanan).
- Invoice (interface `Invoice` dari dosen) ditampilkan dari `invoice.html` dan bisa dicetak / disimpan PDF.
- Katalog Produk: ubah harga, **tambah stok** dan **kurangi stok**. Stok otomatis berkurang saat pesanan disimpan
  (dan kembali jika pesanan dihapus); pesanan ditolak jika stok tidak cukup.
- Item Terjual: daftar semua produk (beserta variasinya) yang sudah terjual di semua pesanan.
- Kelola Buyer, Kelola Seller, dan Metode Pembayaran: CRUD dengan validasi.
- Password seller disimpan sebagai hash PBKDF2-HMAC-SHA256 + salt (password lama plain text otomatis di-hash saat
  login berikutnya). Di Kelola Seller, password yang dikosongkan saat update berarti password lama tetap dipakai.

## Struktur (6 class biasa + 5 subclass inheritance = 11 tabel)

| Class | Tabel | DAO | Controller | FXML |
|---|---|---|---|---|
| Buyer | sopi_buyer | BuyerDAO | BuyerController | buyer_table.fxml |
| Seller | sopi_seller | SellerDAO | SellerController | seller_table.fxml |
| Penjualan | sopi_penjualan | PenjualanDAO | PenjualanController | penjualan_view.fxml |
| MetodePembayaran | sopi_metode | MetodeDAO | MetodeController | metode_table.fxml |
| ProdukKatalog | sopi_produk_katalog | ProdukKatalogDAO | ProdukKatalogController | produk_katalog_table.fxml |
| Produk (abstract) | sopi_produk | ProdukDAO | ProdukController | produk_table.fxml |
| Pakaian, Sepatu, Kacamata, KaosKaki, Topi | sopi_pakaian, sopi_sepatu, sopi_kacamata, sopi_kaoskaki, sopi_topi | (inheritance, lewat ProdukDAO) | (inheritance) | - |

`Pengiriman` adalah interface sehingga tidak punya tabel. Jendela utama dan login ada di package `view`
(`DashboardView`, `LoginView`, `ViewUtil`, `Session`, `InvoiceView`).

## Menjalankan
1. Buka pgAdmin4, pilih database `oop`, jalankan seluruh isi `sql/sopi.sql` (Query Tool).
   Script ini membuat ulang tabel pesanan (data pesanan lama hilang), data buyer/seller/metode/katalog tetap.
2. Cek koneksi di `src/main/java/database/PostgreSQLConnection.java`.
3. Jalankan `App` (konfigurasi di `.vscode/launch.json`, perlu modul javafx.controls, fxml, web).
4. Login: username `eagle`, password `eagle123` (data awal di sql/sopi.sql, tersimpan sebagai hash).
