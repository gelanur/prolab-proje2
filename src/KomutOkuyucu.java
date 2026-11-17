import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** komutlar.txt okuyucusu. Hatalı satırda GirdiHatasi fırlatır; hiçbir satırı sessizce yutmaz. */
public final class KomutOkuyucu {

    private KomutOkuyucu() { }

    public static List<Komut> oku(String yol) throws GirdiHatasi {
        List<Komut> komutlar = new ArrayList<>();
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(yol, StandardCharsets.UTF_8))) {
            String satir;
            int no = 0;
            while ((satir = okuyucu.readLine()) != null) {
                no++;
                if (no == 1 && satir.startsWith("﻿")) {
                    satir = satir.substring(1);
                }
                int yorum = satir.indexOf('#');
                if (yorum >= 0) {
                    satir = satir.substring(0, yorum);
                }
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parca = satir.split("\\s+");
                KomutKaydi.Uretici uretici = KomutKaydi.bul(parca[0]);
                if (uretici == null) {
                    throw new GirdiHatasi(yol, no, "bilinmeyen komut: '" + parca[0] + "'");
                }
                komutlar.add(uretici.uret(Arrays.copyOfRange(parca, 1, parca.length), yol, no));
            }
        } catch (IOException e) {
            throw new GirdiHatasi(yol, 0, "dosya okunamadı: " + e.getMessage());
        }
        return komutlar;
    }
}
