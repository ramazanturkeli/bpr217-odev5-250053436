package servis;

import depo.KitapDeposu;
import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class Kitaplik {
    private final KitapDeposu depo;
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public Kitaplik(KitapDeposu depo) {
        this.depo = depo;
        this.kitaplar = new ArrayList<>();
        this.oturumlar = new ArrayList<>();
    }

    public void verileriYukle() throws IOException {
        kitaplar.clear();
        oturumlar.clear();
        kitaplar.addAll(depo.kitaplariYukle());
        oturumlar.addAll(depo.oturumlariYukle());
    }

    public void verileriKaydet() throws IOException {
        depo.kitaplariKaydet(kitaplar);
        depo.oturumlariKaydet(oturumlar);
    }

    public void kitapEkle(Kitap kitap) {
        boolean kodVarMi = kitaplar.stream()
                .anyMatch(kayitliKitap -> kayitliKitap.getKitapKodu().equalsIgnoreCase(kitap.getKitapKodu()));
        if (kodVarMi) {
            throw new IllegalArgumentException("Bu kitap kodu zaten kayıtlı: " + kitap.getKitapKodu());
        }
        kitaplar.add(kitap);
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();
        for (Kitap kitap : kitaplar) {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        }
        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> kopya = new ArrayList<>(kitaplar);
        kopya.sort(siralama);
        return kopya;
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu);
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı pozitif olmalı.");
        }
        if (kitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Durumu BITTI olan kitaba oturum eklenemez.");
        }

        int mevcutToplam = kitapBazindaToplamOkunanSayfa(kitap.getKitapKodu());
        int yeniToplam = mevcutToplam + okunanSayfa;
        if (yeniToplam > kitap.getSayfaSayisi()) {
            throw new IllegalArgumentException(
                    "Toplam okunan sayfa (" + yeniToplam + ") kitabın sayfa sayısını (" + kitap.getSayfaSayisi() + ") aşamaz."
            );
        }

        OkumaOturumu yeniOturum = new OkumaOturumu(kitap.getKitapKodu(), tarih, okunanSayfa);
        oturumlar.add(yeniOturum);

        if (yeniToplam == kitap.getSayfaSayisi()) {
            kitap.setDurum(OkumaDurumu.BITTI);
        } else if (kitap.getDurum() == OkumaDurumu.OKUNACAK) {
            kitap.setDurum(OkumaDurumu.OKUNUYOR);
        }
    }

    public boolean kitapSil(String kitapKodu) {
        String arananKod = kitapKodu.trim();
        boolean kitapSilindi = kitaplar.removeIf(kitap -> kitap.getKitapKodu().equalsIgnoreCase(arananKod));
        if (kitapSilindi) {
            oturumlar.removeIf(oturum -> oturum.kitapKodu().equalsIgnoreCase(arananKod));
        }
        return kitapSilindi;
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> toplamlar = new EnumMap<>(Tur.class);
        for (OkumaOturumu oturum : oturumlar) {
            Kitap kitap = kitapBul(oturum.kitapKodu());
            if (kitap != null) {
                toplamlar.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum);
            }
        }
        return toplamlar;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            gruplar.computeIfAbsent(oturum.kitapKodu(), kod -> new ArrayList<>()).add(oturum);
        }
        return gruplar;
    }

    public void puanVer(String kitapKodu, int puan) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu);
        }
        if (kitap.getDurum() != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Puan yalnızca BITTI durumundaki kitaplara verilebilir.");
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 1-5 aralığında olmalıdır.");
        }
        kitap.setPuan(puan);
    }

    public List<Kitap> getKitaplar() {
        return new ArrayList<>(kitaplar);
    }

    public Map<OkumaDurumu, Integer> durumBazindaKitapSayilari() {
        Map<OkumaDurumu, Integer> sayilar = new EnumMap<>(OkumaDurumu.class);
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            sayilar.put(durum, 0);
        }
        for (Kitap kitap : kitaplar) {
            sayilar.merge(kitap.getDurum(), 1, Integer::sum);
        }
        return sayilar;
    }

    public Kitap enCokOkunanKitap() {
        Map<String, Integer> sayfaToplamlari = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            sayfaToplamlari.merge(oturum.kitapKodu(), oturum.okunanSayfa(), Integer::sum);
        }

        String enCokKod = null;
        int enYuksekSayfa = 0;
        for (Map.Entry<String, Integer> kayit : sayfaToplamlari.entrySet()) {
            if (kayit.getValue() > enYuksekSayfa) {
                enYuksekSayfa = kayit.getValue();
                enCokKod = kayit.getKey();
            }
        }
        return enCokKod == null ? null : kitapBul(enCokKod);
    }

    public int kitapBazindaToplamOkunanSayfa(String kitapKodu) {
        int toplam = 0;
        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapKodu().equalsIgnoreCase(kitapKodu)) {
                toplam += oturum.okunanSayfa();
            }
        }
        return toplam;
    }

    public double ortalamaPuan() {
        int toplamPuan = 0;
        int puanliKitapSayisi = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                toplamPuan += kitap.getPuan();
                puanliKitapSayisi++;
            }
        }
        if (puanliKitapSayisi == 0) {
            return -1.0;
        }
        return (double) toplamPuan / puanliKitapSayisi;
    }

    public boolean oturumVarMi() {
        return !oturumlar.isEmpty();
    }

    private Kitap kitapBul(String kitapKodu) {
        String aranan = kitapKodu.trim();
        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equalsIgnoreCase(aranan)) {
                return kitap;
            }
        }
        return null;
    }
}