import java.io.IOException;

/**
 * Utility for generating calibrated test tones
 *
 * @author Benjamin Hewitt
 */
public class ToneEngine {
    /** Path to hearing threshold curve */
    public final static String HLFR_PATH = "Data/0db_HL_IEC60318-4.txt";

    private final FrequencyResponse hlfr;
    private final FrequencyResponse tdfr;
    private final double fullScaleSPL;

    /**
     * Create a calibrated tone generator
     * @param tdfrPath path to transducer frequency response file
     * @param fullScaleSPL how many db SPL is 0dBFS at 1khz?
     * @throws IOException problem reading file
     * @throws IllegalArgumentException incorrectly formatted file
     */
    public ToneEngine(String tdfrPath, double fullScaleSPL) throws IOException, IllegalArgumentException {
        hlfr = new FrequencyResponse(HLFR_PATH);
        tdfr = new FrequencyResponse(tdfrPath);
        this.fullScaleSPL = fullScaleSPL;
    }

    /**
     * Play tone at full scale decibels
     * @param hz frequency
     * @param duration in seconds
     * @param dbfs decibels full scale
     */
    public void playToneDbfs( double hz, double duration, double dbfs){
        // Convert dBFS to linear amplitude (0.0 to 1.0)
        double amplitude = Math.pow(10.0, dbfs / 20.0);

        int n = (int) (StdAudio.SAMPLE_RATE * duration);
        double[] samples = new double[n + 1];

        for (int i = 0; i <= n; i++) {
            samples[i] = amplitude * Math.sin(2 * Math.PI * i * hz / StdAudio.SAMPLE_RATE);
        }

        StdAudio.play(samples);
    }

    /**
     * Play a calibrated tone relative to human hearing threshold
     * @param hz frequency
     * @param duration duration
     * @param dbhl db relative to human hearing threshold
     */
    public void playToneDbhl ( double hz, double duration, double dbhl) {
        double frDiff = tdfr.getMagnitude(1000) - tdfr.getMagnitude(hz);
        double hlDiff = hlfr.getMagnitude(hz);
        double dbfs = dbhl - fullScaleSPL + frDiff + hlDiff;
        playToneDbfs(hz, duration, dbfs);
    }

    static void main() throws IOException {
        ToneEngine te = new ToneEngine("IEM_FRs/LETSHUOER S12.txt", 66);
        te.playToneDbhl(1000, 0.5, 10);
    }
}