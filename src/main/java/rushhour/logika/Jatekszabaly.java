package rushhour.logika;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import rushhour.modell.Jarmu;
import rushhour.modell.Lepes;
import rushhour.modell.Palya;

// Itt vannak a játék szabályai, a konzoltól függetlenül.
public class Jatekszabaly {
    private Palya palya;
    private char nyertes = '-';

    public Jatekszabaly(Palya palya) {
        this.palya = palya;
    }

    public Palya getPalya() {
        return palya;
    }

    public char getNyertes() {
        return nyertes;
    }

    // Megszámoljuk a szabad mezőket a jármű előtt, a választott irányban.
    private int szabadTavolsag(Jarmu j, int irany) {
        char[][] racs = palya.racs();
        int sor = j.sor();
        int oszlop = j.oszlop();
        if (irany > 0) {
            if (j.vizszintes()) {
                oszlop += j.hossz() - 1;
            } else {
                sor += j.hossz() - 1;
            }
        }
        int tavolsag = 0;
        while (true) {
            if (j.vizszintes()) {
                oszlop += irany;
            } else {
                sor += irany;
            }
            if (sor < 0 || sor >= palya.sorok() || oszlop < 0 || oszlop >= palya.oszlopok()) {
                // Csak A mehet ki jobbra, és csak B mehet ki balra.
                if ((j.jel() == 'A' && irany == 1) || (j.jel() == 'B' && irany == -1)) {
                    return tavolsag + 1;
                }
                return tavolsag;
            }
            if (racs[sor][oszlop] != '.') {
                return tavolsag;
            }
            tavolsag++;
        }
    }

    public void lep(Lepes lepes) {
        if (nyertes != '-') {
            throw new IllegalArgumentException("A játék már véget ért!");
        }
        int tav = lepes.tavolsag();
        if (tav == 0) {
            throw new IllegalArgumentException("A lépés nem lehet nulla!");
        }
        Jarmu j = palya.keres(lepes.jel());
        int irany = Integer.signum(tav);
        if (Math.abs((long) tav) > szabadTavolsag(j, irany)) {
            throw new IllegalArgumentException("Akadály van az úton, vagy kilépnél a pályáról!");
        }
        Jarmu uj = j.eltol(tav);
        // A saját kijáraton való kilépés azonnal győzelem.
        // A végső táblán az utolsó, még pályán lévő helyzetet őrizzük meg.
        if (uj.oszlop() < 0 || (long) uj.oszlop() + (uj.vizszintes() ? uj.hossz() : 1)
                > palya.oszlopok()) {
            palya = palya.csere(j.eltol(tav - irany));
            nyertes = j.jel();
        } else {
            palya = palya.csere(uj);
        }
    }

    public List<Lepes> lehetsegesLepesek(char jel) {
        List<Lepes> lista = new ArrayList<>();
        if (nyertes != '-') {
            return lista;
        }
        Jarmu j = palya.keres(jel);
        for (int irany : new int[]{-1, 1}) {
            int maximum = szabadTavolsag(j, irany);
            for (int i = 1; i <= maximum; i++) {
                lista.add(new Lepes(jel, i * irany));
            }
        }
        return lista;
    }

    // Előbb egy mozgatható járművet, utána annak egy lépését sorsoljuk.
    // Így akkor sem kerülünk végtelen ciklusba, ha egyik jármű sem mozoghat.
    public Lepes gepLepese(Random veletlen) {
        List<List<Lepes>> lehetosegek = new ArrayList<>();
        for (Jarmu j : palya.jarmuvek()) {
            List<Lepes> lista = lehetsegesLepesek(j.jel());
            if (!lista.isEmpty()) {
                lehetosegek.add(lista);
            }
        }
        if (lehetosegek.isEmpty()) {
            return null;
        }
        List<Lepes> valasztott = lehetosegek.get(veletlen.nextInt(lehetosegek.size()));
        return valasztott.get(veletlen.nextInt(valasztott.size()));
    }
}
