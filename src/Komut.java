/**
 * Bir komut bir nesnedir. Yeni komut eklemek = Komut'u uygulayan yeni sınıf + KomutKaydi'na tek satır.
 */
public interface Komut {

    /** Komutu verilen robot için dünyada yürütür. */
    void uygula(Robot robot, Dunya dunya);

    /** Dosyadaki yazılışı (ör. "ILERI 11") */
    String metin();
}
