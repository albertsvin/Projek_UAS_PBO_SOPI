package main.java.model;

public class MetodePembayaran {
    private int id;
    private final String jenisPembayaran;
    private final float biayaLayanan;

    public MetodePembayaran(int id, String jenisPembayaran, float biayaLayanan) {
        this.id = id;
        this.jenisPembayaran = jenisPembayaran;
        this.biayaLayanan = biayaLayanan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getJenisPembayaran() { return jenisPembayaran; }
    public float getBiayaLayanan() { return biayaLayanan; }

    @Override
    public String toString() {
        return jenisPembayaran;
    }
}
