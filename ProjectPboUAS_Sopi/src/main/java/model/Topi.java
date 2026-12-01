package main.java.model;

public class Topi extends Produk implements Pengiriman {
    private String warna;
    private String jenisTopi;

    public Topi(ProdukKatalog katalog, float harga, int kuantitas,
                String warna, String jenisTopi) {
        super(katalog, harga, kuantitas);
        this.warna = warna;
        this.jenisTopi = jenisTopi;
    }

    public String getWarna() { return warna; }
    public String getJenisTopi() { return jenisTopi; }

    @Override public String getVariasi() { return warna + "," + jenisTopi; }
    @Override public String getVarian1() { return warna; }
    @Override public String getVarian2() { return jenisTopi; }

    @Override
    public float hitungOngkir() { return 12000.0f * kuantitas; }

    @Override
    public void kirim() { System.out.println("Mengirim Topi: " + getNamaProduk()); }

    @Override
    public void tampilkanData() {
        System.out.println("Jenis produk  : Topi");
        System.out.println("Nama produk   : " + getNamaProduk());
        System.out.println("Warna         : " + warna);
        System.out.println("Jenis topi    : " + jenisTopi);
        System.out.println("Harga         : Rp" + harga);
        System.out.println("Kuantitas     : " + kuantitas);
        System.out.println("Subtotal      : Rp" + hitungSubtotal());
    }
}
