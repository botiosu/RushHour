package rushhour.felulet;

import rushhour.modell.Palya;

public class Konzol {
    public void mutat(Palya palya, char nyertes) {
        char[][] racs = palya.racs();
        System.out.print("     ");
        for (int o = 0; o < palya.oszlopok(); o++) {
            System.out.printf("%3s", oszlopNev(o));
        }
        System.out.println();
        for (int s = 0; s < palya.sorok(); s++) {
            System.out.printf("%3d  ", s + 1);
            for (char mezo : racs[s]) {
                System.out.printf("%3c", mezo == nyertes ? '.' : mezo);
            }
            if (s == palya.keres('A').sor()) {
                System.out.print("   -> A kijárata");
            }
            if (s == palya.keres('B').sor()) {
                System.out.print("   B kijárata: balra");
            }
            System.out.println();
        }
    }

    private String oszlopNev(int index) {
        String nev = "";
        for (int n = index + 1; n > 0; n = (n - 1) / 26) {
            nev = (char) ('a' + (n - 1) % 26) + nev;
        }
        return nev;
    }

    public void segitseg() {
        System.out.println("""
                lepes A 2       - A jármű mozgatása jobbra két mezővel
                lepes C -1      - C jármű mozgatása felfelé egy mezővel
                palya           - a pálya megjelenítése
                mentes fajl.txt - aktuális pálya mentése
                betoltes fajl.txt - pálya betöltése
                ranglista       - győzelmek megtekintése
                uj              - új játék
                segitseg        - parancsok
                kilepes         - kilépés
                """);
    }
}
