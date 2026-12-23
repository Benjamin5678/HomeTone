/**
 * This implements the Hughson-Westlake Procedure for finding a persons hearing threshold.
 * Also known as down 10 up 5 the procedure works by either
 * Decreasing the level by 10 when heard or increasing the level by 5 when unheard.
 *
 * @author Benjamin Hewitt
 */
public class Audiologist {
    /** How long to play a test tone for in seconds */
    public final static double TEST_TONE_DURATION = 0.5;
    /** How long to wait for a response in milliseconds */
    public final static int RESPONSE_PERIOD = 2000;

    private final ResponseButton responseButton;
    private final ToneEngine toneEngine;
    private final Audiogram audiogram;

    public Audiologist(ResponseButton responseButton, ToneEngine toneEngine) {
        this.responseButton = responseButton;
        this.toneEngine = toneEngine;
        audiogram = new Audiogram();
    }

    public void runTest() throws InterruptedException {
        for (int band : Audiogram.FREQUENCY_BINS.keySet()) {
            int level = audiogram.bandGetLevel(band);
            while (!audiogram.bandFinished(band)) {
                responseButton.reset();
                toneEngine.playToneDbhl(Audiogram.FREQUENCY_BINS.get(band), TEST_TONE_DURATION, level);
                boolean heard = responseButton.waitForPress(RESPONSE_PERIOD);
                audiogram.recordTest(band, level, heard);
                if (heard) { level -= 10; }
                else { level += 5; }
                if (level > Audiogram.MAX_LEVEL) { level = Audiogram.MAX_LEVEL; }
                audiogram.bandSetLevel(band, level);
            }
        }
    }
}
