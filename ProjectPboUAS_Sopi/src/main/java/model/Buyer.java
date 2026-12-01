package main.java.model;

public class Buyer {
    private int id;
    private String nama;
    private String kota;
    private String jalan;
    private String kecamatan;
    private String rt;
    private String rw;
    private String kodePos;
    private String noHP;

    public Buyer(int id, String nama, String kota, String jalan, String kecamatan,
                 String rt, String rw, String kodePos, String noHP) {
        this.id = id;
        this.nama = nama;
        this.kota = kota;
        this.jalan = jalan;
        this.kecamatan = kecamatan;
        this.rt = rt;
        this.rw = rw;
        this.kodePos = kodePos;
        this.noHP = noHP;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNama() { return nama; }
    public String getKota() { return kota; }
    public String getJalan() { return jalan; }
    public String getKecamatan() { return kecamatan; }
    public String getRt() { return rt; }
    public String getRw() { return rw; }
    public String getKodePos() { return kodePos; }
    public String getNoHP() { return noHP; }

    /** Format alamat sama seperti project lama. */
    public String getAlamat() {
        return kota + ", " + jalan + ", " + kecamatan + ", RT " + rt + "/RW " + rw + ", " + kodePos;
    }

    @Override
    public String toString() {
        return nama;
    }
}
