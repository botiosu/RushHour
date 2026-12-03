package rushhour.modell;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record Palya(int sorok, int oszlopok, List<Jarmu> jarmuvek) {
    public Palya {
        if (sorok <= 0 || oszlopok <= 0) {
            throw new IllegalArgumentException("A pálya mérete legyen pozitív!");
        }
        jarmuvek = List.copyOf(jarmuvek);
        Set<Character> jelek = new HashSet<>();
        boolean[][] foglalt = new boolean[sorok][oszlopok];
        for (Jarmu j : jarmuvek) {
            if (j.jel() < 'A' || j.jel() > 'Z' || !jelek.add(j.jel()) || j.hossz() < 1
                    || j.sor() < 0 || j.oszlop() < 0
                    || (long) j.sor() + (j.vizszintes() ? 1 : j.hossz()) > sorok
                    || (long) j.oszlop() + (j.vizszintes() ? j.hossz() : 1) > oszlopok) {
                throw new IllegalArgumentException("Hibás jármű: " + j.jel());
            }
            if ((j.jel() == 'A' || j.jel() == 'B') && !j.vizszintes()) {
                throw new IllegalArgumentException("A céljárművek vízszintesek!");
            }
            for (int i = 0; i < j.hossz(); i++) {
                int s = j.sor() + (j.vizszintes() ? 0 : i);
                int o = j.oszlop() + (j.vizszintes() ? i : 0);
                if (foglalt[s][o]) {
                    throw new IllegalArgumentException("A járművek átfedik egymást!");
                }
                foglalt[s][o] = true;
            }
        }
        if (!jelek.contains('A') || !jelek.contains('B')) {
            throw new IllegalArgumentException("Az A és a B jármű is szükséges!");
        }
    }

    public Jarmu keres(char jel) {
        for (Jarmu j : jarmuvek) {
            if (j.jel() == jel) {
                return j;
            }
        }
        throw new IllegalArgumentException("Nincs ilyen jármű: " + jel);
    }

    public Palya csere(Jarmu uj) {
        List<Jarmu> lista = new ArrayList<>(jarmuvek);
        lista.set(lista.indexOf(keres(uj.jel())), uj);
        return new Palya(sorok, oszlopok, lista);
    }

    public char[][] racs() {
        char[][] racs = new char[sorok][oszlopok];
        for (char[] sor : racs) {
            Arrays.fill(sor, '.');
        }
        for (Jarmu j : jarmuvek) {
            for (int i = 0; i < j.hossz(); i++) {
                racs[j.sor() + (j.vizszintes() ? 0 : i)]
                    [j.oszlop() + (j.vizszintes() ? i : 0)] = j.jel();
            }
        }
        return racs;
    }

    public static Palya alapPalya() {
        return new Palya(6, 12, List.of(
                new Jarmu('A', 2, 1, 2, true),
                new Jarmu('B', 4, 8, 2, true),
                new Jarmu('C', 1, 5, 3, false),
                new Jarmu('D', 3, 3, 2, false),
                new Jarmu('E', 0, 7, 3, true),
                new Jarmu('F', 5, 5, 2, true)));
    }
}
