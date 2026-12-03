package rushhour.felulet;

// Command minta: minden parancs egy végrehajtható művelet.
@FunctionalInterface
public interface Parancs {
    void vegrehajt(String argumentum) throws Exception;
}
