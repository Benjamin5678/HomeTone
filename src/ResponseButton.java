import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * A helper class for concurrency
 * Implements a button that can be pressed any time during a window
 * Without freezing the entire program or waiting longer than needed
 *
 * @author Benjamin Hewitt
 */
public class ResponseButton {
    private final Semaphore presses = new Semaphore(0);

    public void press() { presses.release(); }

    public void reset() { presses.drainPermits(); }

    public boolean waitForPress(long millis) throws InterruptedException {
        return presses.tryAcquire(millis, TimeUnit.MILLISECONDS);
    }
}