package main.java.model;

/** Abstract class produk yang dibeli dalam sebuah pesanan. */
public abstract class Produk {
    protected int id;
    protected ProdukKatalog katalog;
    protected float harga;      // harga saat dibeli (bisa beda dari harga katalog sekarang)
    protected int kuantitas;

    protected Produk(ProdukKatalog katalog, float harga, int kuantitas) {
        this.katalog = katalog;
        this.harga = harga;
        this.kuantitas = kuantitas;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public ProdukKatalog getKatalog() { return katalog; }
    public int getKatalogId() { return katalog.getId(); }
    public String getNamaProduk() { return katalog.getNama(); }

    public float getHarga() { return harga; }
    public int getKuantitas() { return kuantitas; }

    public void setHarga(float harga) { this.harga = harga; }
    public void setKuantitas(int kuantitas) { this.kuantitas = kuantitas; }

    public float hitungSubtotal() {
        return harga * kuantitas;
    }

    /** Teks variasi untuk tabel dan invoice, contoh: "Kaos,S" atau "Uk.40". */
    public abstract String getVariasi();

    /** Nilai variasi 1 dan 2 untuk disimpan di database. */
    public abstract String getVarian1();

    public abstract String getVarian2();

    public abstract void tampilkanData();

    /** Membuat objek produk sesuai jenis katalognya. */
    public static Produk buat(ProdukKatalog katalog, float harga, int kuantitas,
                              String varian1, String varian2) {
        switch (katalog.getJenis()) {
            case ProdukKatalog.PAKAIAN:
                return new Pakaian(katalog, harga, kuantitas, varian1, varian2);
            case ProdukKatalog.SEPATU:
                return new Sepatu(katalog, harga, kuantitas, Integer.parseInt(varian1));
            case ProdukKatalog.KACAMATA:
                return new Kacamata(katalog, harga, kuantitas, varian1, varian2);
            case ProdukKatalog.KAOSKAKI:
                return new KaosKaki(katalog, harga, kuantitas, varian1, varian2);
            case ProdukKatalog.TOPI:
                return new Topi(katalog, harga, kuantitas, varian1, varian2);
            default:
                throw new IllegalArgumentException("Jenis produk tidak dikenal: " + katalog.getJenis());
        }
    }
}
