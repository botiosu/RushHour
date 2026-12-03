package rushhour.tarolas;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import rushhour.modell.Jarmu;
import rushhour.modell.Palya;

public class PalyaFajl {
    public static Palya betolt(Path fajl) throws IOException {
        List<String> sorok = Files.readAllLines(fajl);
        if (sorok.isEmpty()) {
            throw new IllegalArgumentException("Üres pályafájl!");
        }
        String[] meret = sorok.getFirst().trim().split("\\s+");
        if (meret.length != 2) {
            throw new IllegalArgumentException("Hibás pályaméret!");
        }
        List<Jarmu> lista = new ArrayList<>();
        for (int i = 1; i < sorok.size(); i++) {
            if (sorok.get(i).isBlank()) {
                continue;
            }
            String[] a = sorok.get(i).trim().split("\\s+");
            if (a.length != 5 || a[0].length() != 1 || !(a[4].equals("V") || a[4].equals("F"))) {
                throw new IllegalArgumentException("Hibás járműsor: " + (i + 1));
            }
            lista.add(new Jarmu(a[0].charAt(0), Math.subtractExact(Integer.parseInt(a[1]), 1),
                    Math.subtractExact(Integer.parseInt(a[2]), 1), Integer.parseInt(a[3]), a[4].equals("V")));
        }
        return new Palya(Integer.parseInt(meret[0]), Integer.parseInt(meret[1]), lista);
    }

    public static void ment(Palya palya, Path fajl) throws IOException {
        List<String> sorok = new ArrayList<>();
        sorok.add(palya.sorok() + " " + palya.oszlopok());
        for (Jarmu j : palya.jarmuvek()) {
            sorok.add(j.jel() + " " + (j.sor() + 1) + " " + (j.oszlop() + 1)
                    + " " + j.hossz() + " " + (j.vizszintes() ? "V" : "F"));
        }
        Files.write(fajl, sorok);
    }
}
