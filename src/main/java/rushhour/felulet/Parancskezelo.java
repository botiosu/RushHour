package rushhour.felulet;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class Parancskezelo {
    private final Map<String, Parancs> parancsok = new HashMap<>();

    public void hozzaad(String nev, Parancs parancs) {
        parancsok.put(nev, parancs);
    }

    public void futtat(String bemenet) throws Exception {
        String[] reszek = bemenet.trim().split("\\s+", 2);
        String nev = Normalizer.normalize(reszek[0].toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        Parancs parancs = parancsok.get(nev);
        if (parancs == null) {
            throw new IllegalArgumentException("Ismeretlen parancs. Írd be: segitseg");
        }
        parancs.vegrehajt(reszek.length == 2 ? reszek[1] : "");
    }
}
