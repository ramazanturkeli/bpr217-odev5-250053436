package model;

import java.util.Objects;

public class Kitap {
    private final String kitapKodu;
    private String baslik;
    private String yazar;
    private Tur tur;
    private int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar, Tur tur, int sayfaSayisi) {
        this(kitapKodu, baslik, yazar, tur, sayfaSayisi, OkumaDurumu.OKUNACAK, 0);
    }

    public Kitap(
            String kitapKodu,
            String baslik,
            String yazar,
            Tur tur,
            int sayfaSayisi,
            OkumaDurumu durum,
            int puan
    ) {
        this.kitapKodu = kitapKoduDogrula(kitapKodu);
        setBaslik(baslik);
        setYazar(yazar);
        this.tur = Objects.requireNonNull(tur, "Tür boş olamaz.");
        setSayfaSayisi(sayfaSayisi);
        this.durum = Objects.requireNonNull(durum, "Okuma durumu boş olamaz.");
        setPuan(puan);
    }

    private String kitapKoduDogrula(String kod) {
        if (kod == null) {
            throw new IllegalArgumentException("Kitap kodu boş olamaz.");
        }
        String temizKod = kod.trim();
        if (!temizKod.matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu: " + kod + " (beklenen: KT-007)");
        }
        return temizKod;
    }

    private String metinDogrula(String deger, String alanAdi) {
        if (deger == null) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        String temiz = deger.trim();
        if (temiz.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş veya yalnızca boşluk olamaz.");
        }
        if (temiz.contains(";")) {
            throw new IllegalArgumentException(alanAdi + " alanında ';' karakteri olamaz.");
        }
        return temiz;
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = metinDogrula(baslik, "Başlık");
    }

    public String getYazar() {
        return yazar;
    }

    public void setYazar(String yazar) {
        this.yazar = metinDogrula(yazar, "Yazar");
    }

    public Tur getTur() {
        return tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public void setSayfaSayisi(int sayfaSayisi) {
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1-3000 aralığında olmalı: " + sayfaSayisi);
        }
        this.sayfaSayisi = sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public void setDurum(OkumaDurumu durum) {
        OkumaDurumu yeniDurum = Objects.requireNonNull(durum, "Okuma durumu boş olamaz.");
        if (yeniDurum != OkumaDurumu.BITTI && puan != 0) {
            throw new IllegalArgumentException("Puan yalnızca BITTI durumundaki kitapta 1-5 olabilir.");
        }
        this.durum = yeniDurum;
    }

    public int getPuan() {
        return puan;
    }

    public void setPuan(int puan) {
        if (puan == 0) {
            this.puan = 0;
            return;
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 0 veya 1-5 aralığında olmalı: " + puan);
        }
        if (durum != OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Durum BITTI değilken puan verilemez.");
        }
        this.puan = puan;
    }

    public String csvSatirinaCevir() {
        return String.join(";",
                kitapKodu,
                baslik,
                yazar,
                tur.name(),
                String.valueOf(sayfaSayisi),
                durum.name(),
                String.valueOf(puan));
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("Satır boş.");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 7) {
            throw new IllegalArgumentException("Eksik veya fazla alan (beklenen 7, gelen " + parcalar.length + ").");
        }

        String kod = parcalar[0].trim();
        String baslik = parcalar[1].trim();
        String yazar = parcalar[2].trim();
        String turMetni = parcalar[3].trim();
        String sayfaMetni = parcalar[4].trim();
        String durumMetni = parcalar[5].trim();
        String puanMetni = parcalar[6].trim();

        Tur tur;
        try {
            tur = Tur.valueOf(turMetni);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Bilinmeyen tür: " + turMetni);
        }

        int sayfaSayisi;
        try {
            sayfaSayisi = Integer.parseInt(sayfaMetni);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sayfa sayısı sayı değil: " + sayfaMetni);
        }

        OkumaDurumu durum;
        try {
            durum = OkumaDurumu.valueOf(durumMetni);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Bilinmeyen durum: " + durumMetni);
        }

        int puan;
        try {
            puan = Integer.parseInt(puanMetni);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Puan sayı değil: " + puanMetni);
        }

        return new Kitap(kod, baslik, yazar, tur, sayfaSayisi, durum, puan);
    }

    @Override
    public String toString() {
        String puanMetni = puan == 0 ? "-" : puan + "/5";
        return String.format("%s | %s (%s) | %s | %d sf | %s | Puan: %s",
                kitapKodu, baslik, yazar, tur.getGorunenAd(), sayfaSayisi, durum.getGorunenAd(), puanMetni);
    }
}
