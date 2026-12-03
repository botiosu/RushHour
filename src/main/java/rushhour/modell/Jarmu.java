package rushhour.modell;

// A record mezői nem módosíthatók. Mozgatáskor új járművet készítünk.
public record Jarmu(char jel, int sor, int oszlop, int hossz, boolean vizszintes) {
    public Jarmu eltol(int tavolsag) {
        return new Jarmu(jel, sor + (vizszintes ? 0 : tavolsag),
                oszlop + (vizszintes ? tavolsag : 0), hossz, vizszintes);
    }
}
