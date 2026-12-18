package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {
    public OkumaOturumu {
        if (kitapKodu == null) {
            throw new IllegalArgumentException("Kitap kodu boş olamaz.");
        }
        kitapKodu = kitapKodu.trim();
        if (!kitapKodu.matches("KT-\\d{3}")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu: " + kitapKodu);
        }
        if (tarih == null) {
            throw new IllegalArgumentException("Tarih boş olamaz.");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa pozitif olmalı: " + okunanSayfa);
        }
    }

    public String csvSatirinaCevir() {
        return String.join(";", kitapKodu, tarih.toString(), String.valueOf(okunanSayfa));
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("Oturum satırı boş.");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 3) {
            throw new IllegalArgumentException("Eksik veya fazla alan (beklenen 3, gelen " + parcalar.length + ").");
        }

        String kod = parcalar[0].trim();
        String tarihMetni = parcalar[1].trim();
        String sayfaMetni = parcalar[2].trim();

        LocalDate tarih;
        try {
            tarih = LocalDate.parse(tarihMetni);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Geçersiz tarih: " + tarihMetni);
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(sayfaMetni);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Okunan sayfa sayı değil: " + sayfaMetni);
        }

        return new OkumaOturumu(kod, tarih, sayfa);
    }
}