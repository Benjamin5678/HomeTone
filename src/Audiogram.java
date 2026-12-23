import java.util.*;

/**
 * Data structure for keeping track of hearing test results
 */
public class Audiogram {
    /** The discreet frequencies that the test should measure for */
    public final static Map<Integer, Integer> FREQUENCY_BINS = Map.of(
            0, 125,
            1, 250,
            2, 500,
            3, 1000,
            4, 2000,
            5, 4000,
            6, 6000
    );
    /** A comfortable level for testing to start at */
    public final static int INITIAL_LEVEL = 40;
    /** The highest level test will generate for hearing safety */
    public final static int MAX_LEVEL = 80;

    /** The minimum accuracy to be considered hearing threshold. Defined as what is heard 50% of the time. */
    public final static double THRESHOLD_ACCURACY = 0.5;
    /** The number of tests allowed on a single combination of frequency and volume until a band is considered finished */
    public final static int MAX_TESTS = 3;

    /** A bin for a particular combination of frequency and volume to keep track of how many times it was heard or unheard */
    private static class ResultBin { int heard = 0; int unheard = 0; }
    /** A particular frequency band to keep track of what measured hearing threshold is */
    private static class Band {
        Map<Integer, ResultBin> levels;
        int frequency;
        int testLevel;
        boolean finished;

        Band(int frequency) {
            this.frequency = frequency;
            levels = new TreeMap<>();
            testLevel = INITIAL_LEVEL;
            finished = false;
        }
    }
    private final List<Band> bands;

    public Audiogram() {
        bands = new ArrayList<>();
        for (int f : FREQUENCY_BINS.values()) {
            bands.add(new Band(f));
        }
    }

    public void recordTest(int band, int level, boolean heard) {
        Band b = bands.get(band);
        if (!b.levels.containsKey(level)) {
            b.levels.put(level, new ResultBin());
        }
        ResultBin bin = b.levels.get(level);
        if (heard) {
            bin.heard += 1;
        } else {
            bin.unheard += 1;
        }
        if ((bin.heard + bin.unheard) >= MAX_TESTS) {
            b.finished = true;
        }
    }

    public boolean bandFinished(int band) {
        return bands.get(band).finished;
    }

    public int bandGetLevel(int band) {
        return bands.get(band).testLevel;
    }

    public void bandSetLevel(int band, int newLevel) {
        bands.get(band).testLevel = newLevel;
    }

    /**
     * Get the hearing threshold for a frequency band
     * Pre: band should be finished for valid result
     * @param band index of frequency bands
     * @return hearing threshold in dBHL or -1 if test invalid
     */
    public int getBandResult(int band) {
        Band b = bands.get(band);
        if (!b.finished) { return -1; }
        for (int level : b.levels.keySet()) {
            ResultBin bin = b.levels.get(level);
            double accuracy = (double) bin.heard / (bin.heard + bin.unheard);
            if (accuracy >= THRESHOLD_ACCURACY) { return level; }
        }
        return -1;
    }
}
