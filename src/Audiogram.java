import java.util.ArrayList;
import java.util.List;

/**
 * Data structure for keeping track of hearing test results
 */
public class Audiogram {
    /** The discreet frequencies that the test should measure for */
    public final static List<Double> TEST_FREQUENCIES = new ArrayList<>(List.of(
           125.0, 250.0, 500.0, 1000.0, 2000.0, 4000.0, 6000.0
    ));
    /** A comfortable level for testing to start at */
    public final static double INITIAL_LEVEL = 40;
    /** The highest level test will generate for hearing safety */
    public final static double MAX_LEVEL = 80;

    private record ResultBin(int heard, int unheard) {}
    private record Band(List<ResultBin> levels, double frequency, boolean finished) {}


}
