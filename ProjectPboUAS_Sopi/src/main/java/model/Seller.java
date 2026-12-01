package main.java.model;

public class Seller {
    private int id;
    private final String namaToko;
    private final String alamatToko;
    private final String noHPToko;
    private final String username;
    private final String password; // hash PBKDF2, bukan teks asli

    public Seller(int id, String namaToko, String alamatToko, String noHPToko,
                  String username, String password) {
        this.id = id;
        this.namaToko = namaToko;
        this.alamatToko = alamatToko;
        this.noHPToko = noHPToko;
        this.username = username;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNamaToko() { return namaToko; }
    public String getAlamatToko() { return alamatToko; }
    public String getNoHPToko() { return noHPToko; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    @Override
    public String toString() {
        return namaToko;
    }
}
