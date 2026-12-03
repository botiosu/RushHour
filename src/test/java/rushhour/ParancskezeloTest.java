package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.felulet.Parancs;
import rushhour.felulet.Parancskezelo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ParancskezeloTest {
    @Test
    void parancsFeldolgozasa() throws Exception {
        Parancs parancs = mock(Parancs.class);
        Parancskezelo kezelo = new Parancskezelo();
        kezelo.hozzaad("lepes", parancs);
        assertThrows(IllegalArgumentException.class, () -> kezelo.futtat("rossz"));
        verifyNoInteractions(parancs);
        kezelo.futtat("  LÉPÉS   A 2  ");
        verify(parancs).vegrehajt("A 2");
    }
}
