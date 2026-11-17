import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * harita.txt okuyucusu. Hatalı satırda GirdiHatasi (satır no + neden) fırlatır.
 * Dosya yalnızca standart sınıflarla (BufferedReader/FileReader) okunur.
 */
public final class HaritaOkuyucu {

    private HaritaOkuyucu() { }

    public static Senaryo oku(String yol) throws GirdiHatasi {
        Integer genislik = null;
        Integer yukseklik = null;
        Integer enerji = null;
        Map<Integer, Govde> govdeler = new TreeMap<>();
        Map<Integer, int[]> baslangic = new HashMap<>();
        Zemin[][] zeminler = null;
        boolean haritaBasladi = false;
        int okunanSatir = 0;
        int no = 0;

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(yol, StandardCharsets.UTF_8))) {
            String ham;
            while ((ham = okuyucu.readLine()) != null) {
                no++;
                if (no == 1 && ham.startsWith("﻿")) {
                    ham = ham.substring(1);
                }

                // --- HARITA satırları ---
                if (haritaBasladi && okunanSatir < yukseklik) {
                    String t = ham.trim();
                    if (t.isEmpty() || t.startsWith("#")) {
                        continue;
                    }
                    if (t.length() != genislik) {
                        throw new GirdiHatasi(yol, no, "harita satırı " + genislik + " karakter olmalı, "
                                + t.length() + " karakter var");
                    }
                    for (int x = 0; x < genislik; x++) {
                        char c = t.charAt(x);
                        if (c >= '1' && c <= '9') {
                            int robotNo = c - '0';
                            if (!govdeler.containsKey(robotNo)) {
                                throw new GirdiHatasi(yol, no, "sütun " + x + ": ROBOT " + robotNo
                                        + " tanımlanmamış ama haritada başlangıç hücresi var");
                            }
                            if (baslangic.containsKey(robotNo)) {
                                throw new GirdiHatasi(yol, no, "sütun " + x + ": ROBOT " + robotNo
                                        + " için ikinci bir başlangıç hücresi");
                            }
                            baslangic.put(robotNo, new int[]{x, okunanSatir});
                            zeminler[okunanSatir][x] = ZeminKaydi.olustur('.');   // başlangıç hücresi düzdür
                        } else {
                            Zemin z = ZeminKaydi.olustur(c);
                            if (z == null) {
                                throw new GirdiHatasi(yol, no, "sütun " + x + ": harita dışı karakter '" + c + "'");
                            }
                            zeminler[okunanSatir][x] = z;
                        }
                    }
                    okunanSatir++;
                    continue;
                }

                // --- Başlık satırları ---
                String temiz = ham;
                int yorum = temiz.indexOf('#');
                if (yorum >= 0) {
                    temiz = temiz.substring(0, yorum);
                }
                temiz = temiz.trim();
                if (temiz.isEmpty()) {
                    continue;
                }
                if (haritaBasladi) {
                    throw new GirdiHatasi(yol, no, "harita satırları tamamlandıktan sonra beklenmeyen satır: '"
                            + temiz + "'");
                }
                String[] p = temiz.split("\\s+");
                switch (p[0]) {
                    case "BOYUT" -> {
                        if (genislik != null) {
                            throw new GirdiHatasi(yol, no, "BOYUT ikinci kez tanımlanmış");
                        }
                        if (p.length != 3 || !sayiMi(p[1]) || !sayiMi(p[2])) {
                            throw new GirdiHatasi(yol, no, "BOYUT g y biçiminde iki tam sayı ister");
                        }
                        genislik = Integer.parseInt(p[1]);
                        yukseklik = Integer.parseInt(p[2]);
                        if (genislik < 1 || yukseklik < 1) {
                            throw new GirdiHatasi(yol, no, "BOYUT değerleri en az 1 olmalı");
                        }
                    }
                    case "ENERJI" -> {
                        if (enerji != null) {
                            throw new GirdiHatasi(yol, no, "ENERJI ikinci kez tanımlanmış");
                        }
                        if (p.length != 2 || !sayiMi(p[1])) {
                            throw new GirdiHatasi(yol, no, "ENERJI e biçiminde bir tam sayı ister");
                        }
                        enerji = Integer.parseInt(p[1]);
                        if (enerji < 1) {
                            throw new GirdiHatasi(yol, no, "ENERJI en az 1 olmalı");
                        }
                    }
                    case "ROBOT" -> {
                        if (p.length != 3 || !sayiMi(p[1])) {
                            throw new GirdiHatasi(yol, no, "ROBOT n GOVDE biçiminde olmalı");
                        }
                        int n = Integer.parseInt(p[1]);
                        if (n < Sabitler.ROBOT_NO_EN_AZ || n > Sabitler.ROBOT_NO_EN_COK) {
                            throw new GirdiHatasi(yol, no, "robot numarası " + Sabitler.ROBOT_NO_EN_AZ + "-"
                                    + Sabitler.ROBOT_NO_EN_COK + " arasında olmalı (verilen: " + n + ")");
                        }
                        if (govdeler.containsKey(n)) {
                            throw new GirdiHatasi(yol, no, "ROBOT " + n + " ikinci kez tanımlanmış");
                        }
                        Govde g = GovdeKaydi.olustur(p[2]);
                        if (g == null) {
                            throw new GirdiHatasi(yol, no, "bilinmeyen gövde '" + p[2] + "' (geçerli: "
                                    + String.join(", ", GovdeKaydi.adlar()) + ")");
                        }
                        govdeler.put(n, g);
                    }
                    case "HARITA" -> {
                        if (p.length != 1) {
                            throw new GirdiHatasi(yol, no, "HARITA satırında başka bir şey olmamalı");
                        }
                        if (genislik == null) {
                            throw new GirdiHatasi(yol, no, "HARITA'dan önce BOYUT tanımlanmalı");
                        }
                        if (enerji == null) {
                            throw new GirdiHatasi(yol, no, "HARITA'dan önce ENERJI tanımlanmalı");
                        }
                        if (govdeler.isEmpty()) {
                            throw new GirdiHatasi(yol, no, "HARITA'dan önce en az bir ROBOT tanımlanmalı");
                        }
                        haritaBasladi = true;
                        zeminler = new Zemin[yukseklik][genislik];
                    }
                    default -> throw new GirdiHatasi(yol, no, "bilinmeyen satır: '" + temiz + "'");
                }
            }
        } catch (IOException e) {
            throw new GirdiHatasi(yol, 0, "dosya okunamadı: " + e.getMessage());
        }

        if (!haritaBasladi) {
            throw new GirdiHatasi(yol, no, "HARITA satırı bulunamadı");
        }
        if (okunanSatir < yukseklik) {
            throw new GirdiHatasi(yol, no, "harita " + yukseklik + " satır olmalı, yalnızca " + okunanSatir
                    + " satır var");
        }
        for (Integer robotNo : govdeler.keySet()) {
            if (!baslangic.containsKey(robotNo)) {
                throw new GirdiHatasi(yol, no, "ROBOT " + robotNo + " için haritada başlangıç hücresi yok");
            }
        }
        return new Senaryo(new Harita(genislik, yukseklik, zeminler), enerji, govdeler, baslangic);
    }

    private static boolean sayiMi(String s) {
        return s.matches("\\d{1,9}");
    }
}
