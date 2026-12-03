package rushhour;

import java.nio.file.Path;
import org.slf4j.LoggerFactory;
import rushhour.modell.Palya;
import rushhour.tarolas.PalyaFajl;

public class Main {
    public static void main(String[] args) {
        Palya palya;
        try {
            palya = PalyaFajl.betolt(Path.of(args.length == 0 ? "palya.txt" : args[0]));
        } catch (Exception hiba) {
            System.out.println("Nincs érvényes pályafájl. Az alapértelmezett pálya indul.");
            palya = Palya.alapPalya();
        }
        LoggerFactory.getLogger(Main.class).info("A játék elindult.");
        new Jatek(palya).indit();
    }
}
