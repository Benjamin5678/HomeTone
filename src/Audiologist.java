import java.util.List;

/**
 * This implements the Hughson-Westlake Procedure
 * for finding a persons hearing threshold
 *
 * @author Benjamin Hewitt
 */
public class Audiologist {
    private final ResponseButton responseButton;
    private final ToneEngine toneEngine;

    public Audiologist(ResponseButton responseButton, ToneEngine toneEngine) {
        this.responseButton = responseButton;
        this.toneEngine = toneEngine;
    }

    public void runTest() {

    }
}
