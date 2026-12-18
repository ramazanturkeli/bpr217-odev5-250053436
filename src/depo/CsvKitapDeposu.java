package depo;

import model.Kitap;
import model.OkumaOturumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvKitapDeposu implements KitapDeposu {
    private static final String AYIRAC = ";";
    private static final String KITAPLAR_BASLIK = "kitapkodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUMLAR_BASLIK = "kitapkodu;tarih;okunanSayfa";

    private final Path veriKlasoru;
    private final Path kitaplarDosyasi;
    private final Path oturumlarDosyasi;

    public CsvKitapDeposu() {
        this.veriKlasoru = Path.of("veri");
        this.kitaplarDosyasi = veriKlasoru.resolve("kitaplar.csv");
        this.oturumlarDosyasi = veriKlasoru.resolve("oturumlar.csv");
    }

    private void veriKlasoruHazirla() throws IOException {
        Files.createDirectories(veriKlasoru);
    }

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        veriKlasoruHazirla();
        try (BufferedWriter writer = Files.newBufferedWriter(kitaplarDosyasi, StandardCharsets.UTF_8)) {
            writer.write(KITAPLAR_BASLIK);
            writer.newLine();
            for (Kitap kitap : kitaplar) {
                writer.write(kitap.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        if (!Files.exists(kitaplarDosyasi)) {
            return kitaplar;
        }

        int atlananSayisi = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(kitaplarDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue;
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    Kitap kitap = Kitap.csvSatirindanOlustur(satir);
                    kitaplar.add(kitap);
                } catch (IllegalArgumentException e) {
                    atlananSayisi++;
                    System.out.println("kitaplar.csv " + satirNo + ". satır atlandı: " + e.getMessage());
                }
            }
        }

        System.out.println("Kitap yükleme tamamlandı: " + kitaplar.size() + " satır yüklendi, " + atlananSayisi + " satır atlandı.");
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        veriKlasoruHazirla();
        try (BufferedWriter writer = Files.newBufferedWriter(oturumlarDosyasi, StandardCharsets.UTF_8)) {
            writer.write(OTURUMLAR_BASLIK);
            writer.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                writer.write(oturum.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (!Files.exists(oturumlarDosyasi)) {
            return oturumlar;
        }

        int atlananSayisi = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(oturumlarDosyasi, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue;
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    OkumaOturumu oturum = OkumaOturumu.csvSatirindanOlustur(satir);
                    oturumlar.add(oturum);
                } catch (IllegalArgumentException e) {
                    atlananSayisi++;
                    System.out.println("oturumlar.csv " + satirNo + ". satır atlandı: " + e.getMessage());
                }
            }
        }

        System.out.println("Oturum yükleme tamamlandı: " + oturumlar.size() + " satır yüklendi, " + atlananSayisi + " satır atlandı.");
        return oturumlar;
    }

    public String getAyirac() {
        return AYIRAC;
    }
}
