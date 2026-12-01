package main.java.view;

import main.java.model.Seller;

/** Menyimpan seller yang sedang login. */
public final class Session {
    private static Seller currentSeller;

    private Session() {
    }

    public static Seller getSeller() { return currentSeller; }
    public static void setSeller(Seller seller) { currentSeller = seller; }
}
