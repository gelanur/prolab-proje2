/**
 * Projedeki TÜM sayısal kurallar burada, adı olan sabitler olarak tutulur.
 * "Kayanın maliyetini 4 yap" gibi bir istek yalnızca bu dosyada tek satırı değiştirir.
 */
public final class Sabitler {

    private Sabitler() { }

    // ---- Zemin giriş maliyetleri ----
    public static final int DUZ_MALIYET = 1;

    public static final int TOZ_MALIYET = 2;          // havalı olmayan gövdeler
    public static final int TOZ_UCAN_MALIYET = 1;     // havalı: öder ama savrulur

    public static final int KRATER_MALIYET = 3;       // paletli, kızaklı, ışınlanan
    public static final int KRATER_ATLAMA_MALIYET = 2;// sıçrayan kayanın ardına iner
    public static final int KRATER_UCAN_MALIYET = 1;

    public static final int GOL_UCAN_MALIYET = 1;     // yalnızca havalı doğrudan geçer
    public static final int GOL_ISINLANMA_MALIYET = 3;// ışınlanan gölün ardına ışınlanır

    public static final int BUZ_MALIYET = 2;          // paletli, sıçrayan, ışınlanan
    public static final int BUZ_KAYMA_MALIYET = 1;    // kızaklı: buz bitene kadar tek adım
    public static final int BUZ_UCAN_MALIYET = 1;

    public static final int RAMPA_MALIYET = 1;        // teslim rampasına giriş

    // ---- Kendi eklediğimiz zemin: Sakız ----
    public static final int SAKIZ_MALIYET = 2;        // yapışan gövdeler
    public static final int SAKIZ_SICRAMA_MALIYET = 2;// atlayabilir gövde yapışmadan geçer
    public static final int SAKIZ_UCAN_MALIYET = 1;

    // ---- Girdi sınırları ----
    public static final int ILERI_EN_AZ = 1;
    public static final int ILERI_EN_COK = 99;
    public static final int ROBOT_NO_EN_AZ = 1;
    public static final int ROBOT_NO_EN_COK = 9;
}
