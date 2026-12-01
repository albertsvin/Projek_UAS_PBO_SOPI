package main.java.view;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.stream.Collectors;

import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import main.java.model.Penjualan;
import main.java.model.Produk;

/** Menampilkan nota pesanan (invoice) dari template invoice.html dalam sebuah jendela. */
public final class InvoiceView {
    private InvoiceView() {
    }

    public static void show(Penjualan p) {
        WebView webView = new WebView();
        webView.getEngine().loadContent(buildHtml(p));

        Button printButton = new Button("Cetak / Simpan PDF");
        printButton.getStyleClass().add("custom-button");
        Button closeButton = new Button("Tutup");
        closeButton.getStyleClass().add("secondary-button");

        HBox bar = new HBox(10, printButton, closeButton);
        bar.getStyleClass().add("invoice-bar");

        BorderPane root = new BorderPane();
        root.setTop(bar);
        root.setCenter(webView);

        Stage stage = new Stage();
        stage.setTitle("Nota Pesanan " + p.getNoPesanan());
        Scene scene = new Scene(root, 900, 720);
        try {
            scene.getStylesheets().add(ViewUtil.resolveResource(ViewUtil.STYLE_CSS).toExternalForm());
        } catch (Exception ignored) {
            // tampilan tetap berfungsi tanpa css
        }
        stage.setScene(scene);

        printButton.setOnAction(e -> {
            PrinterJob job = PrinterJob.createPrinterJob(); // null jika tidak ada printer
            if (job != null && job.showPrintDialog(stage)) {
                webView.getEngine().print(job);
                job.endJob();
            }
        });
        closeButton.setOnAction(e -> stage.close());
        stage.show();
    }

    private static String rupiah(float value) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp" + nf.format(Math.round(value));
    }

    private static String esc(String s) {
        if (s == null) return "-";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    static String buildHtml(Penjualan p) {
        try (InputStream in = ViewUtil.resolveResource("/main/resources/invoice.html").openStream()) {
            String template = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));

            StringBuilder rows = new StringBuilder();
            int no = 1;
            for (Produk item : p.getListProduk()) {
                rows.append("<tr><td>").append(no++).append("</td>")
                    .append("<td>").append(esc(item.getNamaProduk())).append("</td>")
                    .append("<td>").append(esc(item.getVariasi())).append("</td>")
                    .append("<td class=\"num\">").append(rupiah(item.getHarga())).append("</td>")
                    .append("<td class=\"num\">").append(item.getKuantitas()).append("</td>")
                    .append("<td class=\"num\">").append(rupiah(item.hitungSubtotal())).append("</td></tr>");
            }

            return template
                    .replace("{{namaPembeli}}", esc(p.getPembeli().getNama()))
                    .replace("{{alamatPembeli}}", esc(p.getPembeli().getAlamat()))
                    .replace("{{noHP}}", esc(p.getPembeli().getNoHP()))
                    .replace("{{namaPenjual}}", esc(p.getPenjual().getNamaToko()))
                    .replace("{{noPesanan}}", esc(p.getNoPesanan()))
                    .replace("{{tanggal}}", esc(p.getTanggal()) + " WIB")
                    .replace("{{metode}}", esc(p.getMetode().getJenisPembayaran()))
                    .replace("{{itemRows}}", rows.toString())
                    .replace("{{subtotal}}", rupiah(p.getSubtotal()))
                    .replace("{{totalQty}}", String.valueOf(p.getTotalKuantitas()))
                    .replace("{{ongkir}}", rupiah(p.getOngkir()))
                    .replace("{{biayaLayanan}}", rupiah(p.getBiayaLayanan()))
                    .replace("{{total}}", rupiah(p.getTotalPembayaran()));
        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><h1>Gagal membuat invoice</h1><p>" + esc(e.getMessage()) + "</p></body></html>";
        }
    }
}
