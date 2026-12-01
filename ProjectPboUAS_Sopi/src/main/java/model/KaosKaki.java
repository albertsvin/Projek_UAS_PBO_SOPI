package main.java.model;

public class KaosKaki extends Produk implements Pengiriman {
    private String warna;
    private String ukuran;

    public KaosKaki(ProdukKatalog katalog, float harga, int kuantitas,
                    String warna, String ukuran) {
        super(katalog, harga, kuantitas);
        this.warna = warna;
        this.ukuran = ukuran;
    }

    public String getWarna() { return warna; }
    public String getUkuran() { return ukuran; }

    @Override public String getVariasi() { return warna + "," + ukuran; }
    @Override public String getVarian1() { return warna; }
    @Override public String getVarian2() { return ukuran; }

    @Override
    public float hitungOngkir() { return 12000.0f * kuantitas; }

    @Override
    public void kirim() { System.out.println("Mengirim Kaos kaki: " + getNamaProduk()); }

    @Override
    public void tampilkanData() {
        System.out.println("Jenis produk  : Kaos kaki");
        System.out.println("Nama produk   : " + getNamaProduk());
        System.out.println("Warna         : " + warna);
        System.out.println("Ukuran        : " + ukuran);
        System.out.println("Harga         : Rp" + harga);
        System.out.println("Kuantitas     : " + kuantitas);
        System.out.println("Subtotal      : Rp" + hitungSubtotal());
    }
}
