/**
 * Bir adımın o anki durumu: gövdelerin hareket pozunu ve efektlerini hesaplarken gördüğü bilgi.
 *
 * @param t       adımın ilerlemesi 0..1
 * @param x,y     robotun o anki (ara) konumu, hücre cinsinden
 * @param altinda robotun o an üzerinde bulunduğu zemin
 */
public record AdimBaglami(Adim adim, double t, double x, double y, Zemin altinda) {

    public Yon yon() { return adim.yonOnce(); }
}
