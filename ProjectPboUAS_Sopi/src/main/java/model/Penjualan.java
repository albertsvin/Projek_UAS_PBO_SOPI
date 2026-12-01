package main.java.model;

import java.util.ArrayList;
import java.util.List;

public class Penjualan {
    private static final int BATAS_PER_PRODUK = 30;
    private static final int BATAS_PER_TRANSAKSI = 100;

    private int id;
    private String noPesanan;
    private String tanggal; // format dd/MM/yyyy HH:mm:ss (WIB)
    private Buyer pembeli;
    private Seller penjual;
    private MetodePembayaran metode;
    private final List<Produk> listProduk = new ArrayList<>();

    public Penjualan(Seller penjual, MetodePembayaran metode) {
        this.penjual = penjual;
        this.metode = metode;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNoPesanan() { return noPesanan; }
    public void setNoPesanan(String noPesanan) { this.noPesanan = noPesanan; }
    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public Buyer getPembeli() { return pembeli; }
    public void setPembeli(Buyer pembeli) { this.pembeli = pembeli; }
    public Seller getPenjual() { return penjual; }
    public MetodePembayaran getMetode() { return metode; }

    public void setMetode(MetodePembayaran metode) {
    this.metode = metode;
}
    public List<Produk> getListProduk() { return listProduk; }

    /** Menambah produk ke keranjang dengan aturan batas pembelian (sama seperti project lama). */
    public void addProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh null.");
        }
        int kuantitas = produk.getKuantitas();
        if (kuantitas <= 0) {
            throw new IllegalArgumentException("Kuantitas harus lebih dari 0.");
        }
        if (kuantitas > getSisaKuantitasProduk(produk.getClass())) {
            throw new IllegalArgumentException("Maksimal pembelian untuk jenis produk ini adalah "
                    + BATAS_PER_PRODUK + " barang per transaksi.");
        }
        if (kuantitas > getSisaKuantitasTransaksi()) {
            throw new IllegalArgumentException("Maksimal total pembelian dalam satu transaksi adalah "
                    + BATAS_PER_TRANSAKSI + " barang.");
        }
        listProduk.add(produk);
    }

    public int getSisaKuantitasProduk(Class<? extends Produk> jenisProduk) {
        int total = 0;
        for (Produk p : listProduk) {
            if (jenisProduk.isInstance(p)) total += p.getKuantitas();
        }
        return Math.max(0, BATAS_PER_PRODUK - total);
    }

    public int getSisaKuantitasTransaksi() {
        return Math.max(0, BATAS_PER_TRANSAKSI - getTotalKuantitas());
    }

    public int getTotalKuantitas() {
        int total = 0;
        for (Produk p : listProduk) total += p.getKuantitas();
        return total;
    }

    public float getSubtotal() {
        float total = 0;
        for (Produk p : listProduk) total += p.hitungSubtotal();
        return total;
    }

    public float getOngkir() {
        float total = 0;
        for (Produk p : listProduk) {
            if (p instanceof Pengiriman) total += ((Pengiriman) p).hitungOngkir();
        }
        return total;
    }

    public float getBiayaLayanan() {
        return metode == null ? 0 : metode.getBiayaLayanan();
    }

    public float getTotalPembayaran() {
        return getSubtotal() + getOngkir() + getBiayaLayanan();
    }
}
