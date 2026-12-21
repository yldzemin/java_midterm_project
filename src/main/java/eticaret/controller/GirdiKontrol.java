package eticaret.controller;

import eticaret.arayuzler.Kaydedilebilir;
import javafx.scene.control.TextField;

// Ekrandaki metin kutularından (TextField) değer okurken yapılan ortak kontroller.
// Hatalı girişte IllegalArgumentException fırlatılır; controller bunu yakalayıp Alert ile gösterir.
public class GirdiKontrol {

    // Boş olamaz ve ";" içeremez (";" dosyada alan ayıracı olduğu için kayıtları bozardı).
    // Not: PasswordField, TextField'dan türediği için şifre kutuları da buraya verilebilir (upcasting).
    public static String metinAl(TextField alan, String alanAdi) {
        String metin = alan.getText().trim();
        if (metin.isEmpty()) {
            throw new IllegalArgumentException("'" + alanAdi + "' boş bırakılamaz!");
        }
        if (metin.contains(Kaydedilebilir.AYIRAC)) {
            throw new IllegalArgumentException("'" + alanAdi + "' içinde ';' karakteri kullanılamaz!");
        }
        return metin;
    }

    // KAVRAM: Unchecked istisna + try-catch – Double.parseDouble("abc") NumberFormatException fırlatır.
    // Onu yakalayıp kullanıcının anlayacağı bir mesajla YENİ bir IllegalArgumentException fırlatıyoruz.
    // (Yakalanan istisnanın kendisini tekrar fırlatma, yani yeniden fırlatma, SiparisYonetimi.siparisVer()'dedir.)
    public static double ondalikSayiAl(TextField alan, String alanAdi) {
        String metin = metinAl(alan, alanAdi).replace(',', '.');   // "12,5" yazılırsa da kabul et
        try {
            return Double.parseDouble(metin);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + alanAdi + "' bir sayı olmalı! Girilen: " + metin);
        }
    }

    public static int tamSayiAl(TextField alan, String alanAdi) {
        String metin = metinAl(alan, alanAdi);
        try {
            return Integer.parseInt(metin);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + alanAdi + "' bir tam sayı olmalı! Girilen: " + metin);
        }
    }

    // KAVRAM: Method overloading – ondalikSayiAl'ın 3 parametreli hali.
    // Kutu boşsa varsayılan değeri döndürür (filtrelerde "boş = sınır yok" anlamında kullanılır).
    public static double ondalikSayiAl(TextField alan, String alanAdi, double varsayilan) {
        if (alan.getText().trim().isEmpty()) {
            return varsayilan;
        }
        return ondalikSayiAl(alan, alanAdi);
    }
}
