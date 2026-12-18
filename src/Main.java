import depo.CsvKitapDeposu;
import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.Tur;
import servis.Kitaplik;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String BASLIK_SATIRI = "BPR217 Ödev 5 | Ramazan Faruk Türkeli | 250053436";

    public static void main(String[] args) {
        System.out.println(BASLIK_SATIRI);

        KitapDeposu depo = new CsvKitapDeposu();
        Kitaplik kitaplik = new Kitaplik(depo);

        try {
            kitaplik.verileriYukle();
        } catch (IOException e) {
            System.out.println("Veriler yüklenirken hata oluştu: " + e.getMessage());
        }

        try (Scanner scanner = new Scanner(System.in)) {
            boolean calisiyor = true;
            while (calisiyor) {
                menuYazdir();
                String secim = scanner.nextLine().trim();

                switch (secim) {
                    case "1" -> kitapEkleMenusu(scanner, kitaplik);
                    case "2" -> listeleAltMenusu(scanner, kitaplik);
                    case "3" -> filtreleAltMenusu(scanner, kitaplik);
                    case "4" -> oturumEkleMenusu(scanner, kitaplik);
                    case "5" -> puanVerMenusu(scanner, kitaplik);
                    case "6" -> istatistikleriYazdir(kitaplik);
                    case "7" -> kitapSilMenusu(scanner, kitaplik);
                    case "8" -> kaydetMenusu(kitaplik);
                    case "0" -> {
                        kaydetMenusu(kitaplik);
                        calisiyor = false;
                        System.out.println("Çıkış yapılıyor.");
                    }
                    default -> System.out.println("Geçersiz menü seçimi.");
                }
            }
        }
    }

    private static void menuYazdir() {
        System.out.println();
        System.out.println("1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
        System.out.print("Seçiminiz: ");
    }

    private static void kitapEkleMenusu(Scanner scanner, Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu (örn. KT-007): ");
            String kod = scanner.nextLine();
            System.out.print("Başlık: ");
            String baslik = scanner.nextLine();
            System.out.print("Yazar: ");
            String yazar = scanner.nextLine();
            Tur tur = turSec(scanner);
            System.out.print("Sayfa sayısı (1-3000): ");
            int sayfaSayisi = Integer.parseInt(scanner.nextLine().trim());

            Kitap kitap = new Kitap(kod, baslik, yazar, tur, sayfaSayisi);
            kitaplik.kitapEkle(kitap);
            System.out.println("Kitap eklendi.");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void listeleAltMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.println("Sıralama seçin:");
        System.out.println("1) Başlığa göre");
        System.out.println("2) Önce türe sonra başlığa göre");
        System.out.println("3) Sayfa sayısına göre (büyükten küçüğe)");
        System.out.print("Seçiminiz: ");
        String secim = scanner.nextLine().trim();

        List<Kitap> liste = switch (secim) {
            case "1" -> kitaplik.sirala(Comparator.comparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER));
            case "2" -> kitaplik.sirala(
                    Comparator.comparing(Kitap::getTur)
                            .thenComparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER)
            );
            case "3" -> kitaplik.sirala(Comparator.comparingInt(Kitap::getSayfaSayisi).reversed());
            default -> {
                System.out.println("Geçersiz sıralama seçimi, varsayılan sıra gösteriliyor.");
                yield kitaplik.getKitaplar();
            }
        };

        listeYazdir(liste);
    }

    private static void filtreleAltMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.println("Filtre seçin:");
        System.out.println("1) Bitenler");
        System.out.println("2) 300 sayfadan uzunlar");
        System.out.println("3) Seçilen türdekiler");
        System.out.println("4) Yazar adında metin geçenler");
        System.out.print("Seçiminiz: ");
        String secim = scanner.nextLine().trim();

        List<Kitap> sonuc = switch (secim) {
            case "1" -> kitaplik.filtrele(kitap -> kitap.getDurum() == OkumaDurumu.BITTI);
            case "2" -> kitaplik.filtrele(kitap -> kitap.getSayfaSayisi() > 300);
            case "3" -> {
                Tur secilenTur = turSec(scanner);
                yield kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
            }
            case "4" -> {
                System.out.print("Yazar araması: ");
                String aranan = scanner.nextLine().trim().toLowerCase();
                yield kitaplik.filtrele(kitap -> kitap.getYazar().toLowerCase().contains(aranan));
            }
            default -> {
                System.out.println("Geçersiz filtre seçimi.");
                yield List.of();
            }
        };

        listeYazdir(sonuc);
    }

    private static void oturumEkleMenusu(Scanner scanner, Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu: ");
            String kod = scanner.nextLine().trim();
            System.out.print("Tarih (yyyy-aa-gg, boş bırakılırsa bugün): ");
            String tarihMetni = scanner.nextLine().trim();
            LocalDate tarih = tarihMetni.isEmpty() ? LocalDate.now() : LocalDate.parse(tarihMetni);

            System.out.print("Okunan sayfa: ");
            int sayfa = Integer.parseInt(scanner.nextLine().trim());

            kitaplik.oturumEkle(kod, tarih, sayfa);
            System.out.println("Okuma oturumu eklendi.");
        } catch (DateTimeParseException e) {
            System.out.println("Hata: Geçersiz tarih biçimi (yyyy-aa-gg olmalı).");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void puanVerMenusu(Scanner scanner, Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu: ");
            String kod = scanner.nextLine().trim();
            System.out.print("Puan (1-5): ");
            int puan = Integer.parseInt(scanner.nextLine().trim());

            kitaplik.puanVer(kod, puan);
            System.out.println("Puan kaydedildi.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void kitapSilMenusu(Scanner scanner, Kitaplik kitaplik) {
        System.out.print("Silinecek kitap kodu: ");
        String kod = scanner.nextLine().trim();
        if (kitaplik.kitapSil(kod)) {
            System.out.println("Kitap ve ilgili oturumlar silindi.");
        } else {
            System.out.println("Bu kodla kayıtlı kitap bulunamadı.");
        }
    }

    private static void istatistikleriYazdir(Kitaplik kitaplik) {
        List<Kitap> kitaplar = kitaplik.getKitaplar();
        System.out.println("Toplam kitap sayısı: " + kitaplar.size());

        Map<OkumaDurumu, Integer> durumSayilari = kitaplik.durumBazindaKitapSayilari();
        System.out.println("Duruma göre kitap sayıları:");
        durumSayilari.forEach((durum, sayi) ->
                System.out.println("  " + durum.getGorunenAd() + ": " + sayi));

        Map<Tur, Integer> turSayfalari = kitaplik.turBazindaOkunanSayfa();
        System.out.println("Tür bazında okunan sayfa:");
        if (turSayfalari.isEmpty()) {
            System.out.println("  Henüz oturum kaydı yok.");
        } else {
            turSayfalari.forEach((tur, sayfa) ->
                    System.out.println("  " + tur.getGorunenAd() + ": " + sayfa));
        }

        Kitap enCokOkunan = kitaplik.enCokOkunanKitap();
        if (enCokOkunan == null) {
            System.out.println("En çok sayfa okunan kitap: Henüz oturum kaydı yok.");
        } else {
            int toplam = kitaplik.kitapBazindaToplamOkunanSayfa(enCokOkunan.getKitapKodu());
            System.out.println("En çok sayfa okunan kitap: " + enCokOkunan.getBaslik() + " (" + toplam + " sayfa)");
        }

        double ortalama = kitaplik.ortalamaPuan();
        if (ortalama < 0) {
            System.out.println("Ortalama puan: Henüz puan verilmiş bitmiş kitap yok.");
        } else {
            System.out.printf("Ortalama puan: %.2f%n", ortalama);
        }
    }

    private static void kaydetMenusu(Kitaplik kitaplik) {
        try {
            kitaplik.verileriKaydet();
            System.out.println("Veriler kaydedildi.");
        } catch (IOException e) {
            System.out.println("Kaydetme hatası: " + e.getMessage());
        }
    }

    private static Tur turSec(Scanner scanner) {
        Tur[] turler = Tur.values();
        for (int i = 0; i < turler.length; i++) {
            System.out.println((i + 1) + ") " + turler[i].getGorunenAd() + " (" + turler[i].name() + ")");
        }
        System.out.print("Tür seçin: ");
        int secim = Integer.parseInt(scanner.nextLine().trim());
        if (secim < 1 || secim > turler.length) {
            throw new IllegalArgumentException("Geçersiz tür seçimi.");
        }
        return turler[secim - 1];
    }

    private static void listeYazdir(List<Kitap> kitaplar) {
        if (kitaplar.isEmpty()) {
            System.out.println("Gösterilecek kitap yok.");
            return;
        }
        kitaplar.forEach(kitap -> System.out.println(" - " + kitap));
    }
}