package main.java.model;

public class Kacamata extends Produk implements Pengiriman {
    private String warna;
    private String tipeLensa;

    public Kacamata(ProdukKatalog katalog, float harga, int kuantitas,
                    String warna, String tipeLensa) {
        super(katalog, harga, kuantitas);
        this.warna = warna;
        this.tipeLensa = tipeLensa;
    }

    public String getWarna() { return warna; }
    public String getTipeLensa() { return tipeLensa; }

    @Override public String getVariasi() { return warna + "," + tipeLensa; }
    @Override public String getVarian1() { return warna; }
    @Override public String getVarian2() { return tipeLensa; }

    @Override
    public float hitungOngkir() { return 12000.0f * kuantitas; }

    @Override
    public void kirim() { System.out.println("Mengirim Kacamata: " + getNamaProduk()); }

    @Override
    public void tampilkanData() {
        System.out.println("Jenis produk  : Kacamata");
        System.out.println("Nama produk   : " + getNamaProduk());
        System.out.println("Warna         : " + warna);
        System.out.println("Tipe lensa    : " + tipeLensa);
        System.out.println("Harga         : Rp" + harga);
        System.out.println("Kuantitas     : " + kuantitas);
        System.out.println("Subtotal      : Rp" + hitungSubtotal());
    }
}
