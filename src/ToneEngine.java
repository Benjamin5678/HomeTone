/**
 * Utility for generating calibrated test tones
 */

public static class ToneEngine {
    private static FrequencyResponse hlfr;
    private static FrequencyResponse tdfr;

    public ToneEngine(String tdfrPath) throws IOException, IllegalArgumentException {
        hlfr = new FrequencyResponse("Data/0db_HL_IEC60318-4.txt");
        tdfr = new FrequencyResponse(tdfrPath);
    }

    /**
     * Play tone at full scale decibels
     * @param hz frequency
     * @param duration in seconds
     * @param dbfs decibels full scale
     */
    public static void playToneDbfs( double hz, double duration, double dbfs){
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
     * @param fullScaleSPL how many dBSPL is 0dBFS at 1khz
     */
    public void playToneDbhl ( double hz, double duration, double dbhl, double fullScaleSPL) {
        double frDiff = tdfr.getMagnitude(1000) - tdfr.getMagnitude(hz);
        double hlDiff = hlfr.getMagnitude(hz);
        double dbfs = dbhl - fullScaleSPL + frDiff + hlDiff;
        playToneDbfs(hz, duration, dbfs);
    }
}

void main() throws IOException {
    ToneEngine te = new ToneEngine("IEM_FRs/LETSHUOER S12.txt");
    te.playToneDbhl(1000, 0.5, 10, 66);
}