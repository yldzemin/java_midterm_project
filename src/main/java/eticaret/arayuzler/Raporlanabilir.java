package eticaret.arayuzler;

// KAVRAM: Interface – rapor üretebilen sınıflar bu arayüzü uygular.
// Satici (kendi satış raporu) ve ileride SiparisYonetimi (platform raporu) uygular.
public interface Raporlanabilir {

    // KAVRAM: final sabit – platformun her satıştan aldığı komisyon oranı (%10).
    // Arayüzde yazıldığı için otomatik olarak public static final'dır, değiştirilemez.
    // Her yerden Raporlanabilir.KOMISYON_ORANI diye erişilir.
    double KOMISYON_ORANI = 0.10;

    String raporOlustur();
}
