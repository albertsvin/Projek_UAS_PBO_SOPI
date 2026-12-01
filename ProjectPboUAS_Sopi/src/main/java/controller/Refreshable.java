package main.java.controller;

/** Controller yang datanya bisa dimuat ulang dari database (dipanggil saat tab dipilih). */
public interface Refreshable {
    void refresh();
}
