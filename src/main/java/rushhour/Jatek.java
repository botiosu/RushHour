package rushhour;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;
import rushhour.felulet.Konzol;
import rushhour.felulet.Parancskezelo;
import rushhour.logika.Jatekszabaly;
import rushhour.modell.Lepes;
import rushhour.modell.Palya;
import rushhour.tarolas.PalyaFajl;
import rushhour.tarolas.Ranglista;

public class Jatek {
    private Jatekszabaly szabaly;
    private final Konzol konzol = new Konzol();
    private final Ranglista ranglista = new Ranglista();
    private final Random veletlen = new Random();
    private String nev;
    private boolean fut = true;
    private boolean befejezve;

    public Jatek(Palya palya) {
        szabaly = new Jatekszabaly(palya);
    }

    public void indit() {
        Scanner olvaso = new Scanner(System.in);
        System.out.println("=== RUSH HOUR ===");
        System.out.print("Mi a neved? ");
        if (!olvaso.hasNextLine()) {
            return;
        }
        nev = olvaso.nextLine().trim();
        if (nev.isEmpty()) {
            nev = "Játékos";
        }
        if (nev.equalsIgnoreCase("Számítógép")) {
            nev += " (ember)";
        }
        try {
            ranglista.regisztral(nev);
            ranglista.regisztral("Számítógép");
        } catch (SQLException hiba) {
            System.out.println("A ranglista adatbázisa nem érhető el. A játék ettől még működik.");
        }
        Parancskezelo kezelo = new Parancskezelo();
        kezelo.hozzaad("lepes", this::emberLepese);
        kezelo.hozzaad("palya", a -> mutat());
        kezelo.hozzaad("segitseg", a -> konzol.segitseg());
        kezelo.hozzaad("mentes", a -> {
            if (befejezve) {
                throw new IllegalArgumentException("Csak folyamatban lévő játék menthető!");
            }
            PalyaFajl.ment(szabaly.getPalya(), Path.of(a));
            System.out.println("Pálya elmentve.");
        });
        kezelo.hozzaad("betoltes", a -> ujJatek(PalyaFajl.betolt(Path.of(a))));
        kezelo.hozzaad("uj", a -> ujJatek(Palya.alapPalya()));
        kezelo.hozzaad("ranglista", a -> ranglista.kiir());
        kezelo.hozzaad("kilepes", a -> fut = false);
        System.out.println("Szia, " + nev + "! A te autód az A. A gépé a B.");
        konzol.segitseg();
        mutat();
        if (nincsLepes()) {
            befejezve = true;
            System.out.println("Döntetlen: nincs szabályos lépés.");
        }
        while (fut) {
            System.out.print("Parancs: ");
            if (!olvaso.hasNextLine()) {
                break;
            }
            try {
                kezelo.futtat(olvaso.nextLine());
            } catch (Exception hiba) {
                System.out.println("Hiba: " + hiba.getMessage());
            }
        }
        System.out.println("Viszlát!");
    }

    private void ujJatek(Palya palya) {
        szabaly = new Jatekszabaly(palya);
        befejezve = nincsLepes();
        mutat();
        if (befejezve) {
            System.out.println("Döntetlen: nincs szabályos lépés.");
        }
    }

    private void mutat() {
        konzol.mutat(szabaly.getPalya(), szabaly.getNyertes());
    }

    private boolean nincsLepes() {
        for (var jarmu : szabaly.getPalya().jarmuvek()) {
            if (!szabaly.lehetsegesLepesek(jarmu.jel()).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void emberLepese(String argumentum) throws Exception {
        if (befejezve) {
            throw new IllegalArgumentException("A játék véget ért. Írd be: uj");
        }
        String[] adatok = argumentum.toUpperCase(Locale.ROOT).split("\\s+");
        if (adatok.length != 2 || adatok[0].length() != 1) {
            throw new IllegalArgumentException("Példa: lepes A 2");
        }
        int tavolsag;
        try {
            tavolsag = Integer.parseInt(adatok[1]);
        } catch (NumberFormatException hiba) {
            throw new IllegalArgumentException("A távolság egész szám legyen!");
        }
        szabaly.lep(new Lepes(adatok[0].charAt(0), tavolsag));
        if (szabaly.getNyertes() == '-') {
            Lepes gep = szabaly.gepLepese(veletlen);
            if (gep == null) {
                befejezve = true;
                System.out.println("Döntetlen: nincs szabályos lépés.");
            } else {
                System.out.println("A gép lépése: " + gep.jel() + " " + gep.tavolsag());
                szabaly.lep(gep);
            }
        }
        mutat();
        if (szabaly.getNyertes() != '-') {
            befejezve = true;
            String nyertes = szabaly.getNyertes() == 'A' ? nev : "Számítógép";
            System.out.println("Győztes: " + nyertes);
            try {
                ranglista.rogzit(nyertes);
            } catch (SQLException hiba) {
                System.out.println("A győzelmet nem sikerült az adatbázisba menteni.");
            }
        } else if (!befejezve && nincsLepes()) {
            befejezve = true;
            System.out.println("Döntetlen: nincs szabályos lépés.");
        }
    }
}
