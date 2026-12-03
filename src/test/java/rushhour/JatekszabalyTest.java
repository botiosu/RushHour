package rushhour;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import rushhour.logika.Jatekszabaly;
import rushhour.modell.Jarmu;
import rushhour.modell.Lepes;
import rushhour.modell.Palya;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JatekszabalyTest {
    @Test
    void szabalyosEsHibasLepesek() {
        Jatekszabaly j = new Jatekszabaly(Palya.alapPalya());
        assertEquals('-', j.getNyertes());
        j.lep(new Lepes('A', 2));
        assertEquals(3, j.getPalya().keres('A').oszlop());
        Palya elozo = j.getPalya();
        assertThrows(IllegalArgumentException.class, () -> j.lep(new Lepes('A', 3)));
        assertEquals(elozo, j.getPalya());
        assertThrows(IllegalArgumentException.class, () -> j.lep(new Lepes('A', 0)));
        assertThrows(IllegalArgumentException.class, () -> j.lep(new Lepes('A', -5)));
        assertThrows(IllegalArgumentException.class, () -> j.lep(new Lepes('Z', 1)));
        assertThrows(IllegalArgumentException.class, () -> j.lep(new Lepes('A', Integer.MIN_VALUE)));
        j.lep(new Lepes('A', -2));
        j.lep(new Lepes('D', -1));
        j.lep(new Lepes('D', 1));
        assertEquals(3, j.getPalya().keres('D').sor());
    }

    @Test
    void mindketJarmuKijuthat() {
        Palya p = new Palya(2, 5, List.of(new Jarmu('A', 0, 1, 2, true),
                new Jarmu('B', 1, 2, 2, true)));
        Jatekszabaly a = new Jatekszabaly(p);
        a.lep(new Lepes('A', 2));
        assertEquals('-', a.getNyertes());
        a.lep(new Lepes('A', 1));
        assertEquals('A', a.getNyertes());
        assertTrue(a.lehetsegesLepesek('A').isEmpty());
        assertNull(a.gepLepese(new Random(1)));
        assertThrows(IllegalArgumentException.class, () -> a.lep(new Lepes('B', -1)));
        Jatekszabaly b = new Jatekszabaly(p);
        b.lep(new Lepes('B', -3));
        assertEquals('B', b.getNyertes());
    }

    @Test
    void veletlenLepesMindigSzabalyos() {
        Jatekszabaly j = new Jatekszabaly(Palya.alapPalya());
        assertTrue(j.lehetsegesLepesek('A').contains(new Lepes('A', 2)));
        assertFalse(j.lehetsegesLepesek('A').contains(new Lepes('A', 3)));
        for (int i = 0; i < 30; i++) {
            Jatekszabaly uj = new Jatekszabaly(Palya.alapPalya());
            Lepes lepes = uj.gepLepese(new Random(i));
            assertTrue(uj.lehetsegesLepesek(lepes.jel()).contains(lepes));
            uj.lep(lepes);
        }
        Palya tele = new Palya(1, 4, List.of(new Jarmu('A', 0, 0, 2, true),
                new Jarmu('B', 0, 2, 2, true)));
        assertNull(new Jatekszabaly(tele).gepLepese(new Random(1)));
    }
}
