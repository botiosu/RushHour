package rushhour;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.modell.Palya;
import rushhour.tarolas.PalyaFajl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PalyaFajlTest {
    @TempDir
    Path mappa;

    @Test
    void mentesEsBetoltes() throws Exception {
        Path fajl = mappa.resolve("palya.txt");
        PalyaFajl.ment(Palya.alapPalya(), fajl);
        assertEquals(Palya.alapPalya(), PalyaFajl.betolt(fajl));
        Files.writeString(fajl, "2 5\nA 1 1 2 V\nB 1 2 2 V\n");
        assertThrows(IllegalArgumentException.class, () -> PalyaFajl.betolt(fajl));
    }
}
