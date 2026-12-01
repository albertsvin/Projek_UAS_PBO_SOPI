package main.java.model;

/** Daftar produk yang dijual toko (tabel sopi_produk_katalog). */
public class ProdukKatalog {
    public static final String PAKAIAN = "PAKAIAN";
    public static final String SEPATU = "SEPATU";
    public static final String KACAMATA = "KACAMATA";
    public static final String KAOSKAKI = "KAOSKAKI";
    public static final String TOPI = "TOPI";

    private final int id;
    private final String jenis;
    private final String nama;
    private float harga;
    private int stok;

    public ProdukKatalog(int id, String jenis, String nama, float harga, int stok) {
        this.id = id;
        this.jenis = jenis;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public int getId() { return id; }
    public String getJenis() { return jenis; }
    public String getNama() { return nama; }
    public float getHarga() { return harga; }
    public void setHarga(float harga) { this.harga = harga; }
    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public Produk buatProduk(int kuantitas, String varian1, String varian2) {
        return Produk.buat(this, harga, kuantitas, varian1, varian2);
    }

    @Override
    public String toString() {
        return nama;
    }
}
