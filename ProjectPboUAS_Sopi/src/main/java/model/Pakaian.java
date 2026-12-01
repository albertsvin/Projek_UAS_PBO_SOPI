package main.java.model;

public class Pakaian extends Produk implements Pengiriman {
    private String jenisPakaian;
    private String ukuran;

    public Pakaian(ProdukKatalog katalog, float harga, int kuantitas,
                   String jenisPakaian, String ukuran) {
        super(katalog, harga, kuantitas);
        this.jenisPakaian = jenisPakaian;
        this.ukuran = ukuran;
    }

    public String getJenisPakaian() { return jenisPakaian; }
    public String getUkuran() { return ukuran; }

    @Override public String getVariasi() { return jenisPakaian + "," + ukuran; }
    @Override public String getVarian1() { return jenisPakaian; }
    @Override public String getVarian2() { return ukuran; }

    @Override
    public float hitungOngkir() { return 12000.0f * kuantitas; }

    @Override
    public void kirim() { System.out.println("Mengirim pakaian: " + getNamaProduk()); }

    @Override
    public void tampilkanData() {
        System.out.println("Jenis produk  : Pakaian");
        System.out.println("Nama produk   : " + getNamaProduk());
        System.out.println("Jenis pakaian : " + jenisPakaian);
        System.out.println("Ukuran        : " + ukuran);
        System.out.println("Harga         : Rp" + harga);
        System.out.println("Kuantitas     : " + kuantitas);
        System.out.println("Subtotal      : Rp" + hitungSubtotal());
    }
}
