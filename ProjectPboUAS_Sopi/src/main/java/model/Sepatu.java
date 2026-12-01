package main.java.model;

public class Sepatu extends Produk implements Pengiriman {
    private int ukuranSepatu;

    public Sepatu(ProdukKatalog katalog, float harga, int kuantitas, int ukuranSepatu) {
        super(katalog, harga, kuantitas);
        this.ukuranSepatu = ukuranSepatu;
    }

    public int getUkuranSepatu() { return ukuranSepatu; }

    @Override public String getVariasi() { return "Uk." + ukuranSepatu; }
    @Override public String getVarian1() { return String.valueOf(ukuranSepatu); }
    @Override public String getVarian2() { return null; }

    @Override
    public float hitungOngkir() { return 18000.0f * kuantitas; }

    @Override
    public void kirim() { System.out.println("Mengirim sepatu: " + getNamaProduk()); }

    @Override
    public void tampilkanData() {
        System.out.println("Jenis produk  : Sepatu");
        System.out.println("Nama produk   : " + getNamaProduk());
        System.out.println("Ukuran sepatu : " + ukuranSepatu);
        System.out.println("Harga         : Rp" + harga);
        System.out.println("Kuantitas     : " + kuantitas);
        System.out.println("Subtotal      : Rp" + hitungSubtotal());
    }
}
