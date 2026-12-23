import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Representation for db vs frequency curves
 * Uses .frd plaintext file format. Example:
 * * Example .frd
 * * hz    db     phase
 * 100.0   84.2   -12.4
 * 125.0   85.0    -8.1
 *
 * @author Benjamin Hewitt
 */
public class FrequencyResponse {
    private record FREntry(double hz, double db) {}
    private final List<FREntry> FRList;

    /**
     * Constructor using file path
     * @param path path to .txt file in frd format
     * @throws IOException problem reading file
     * @throws IllegalArgumentException incorrect file format
     */
    public FrequencyResponse(String path) throws IOException, IllegalArgumentException {
        FRList = new ArrayList<>();

        BufferedReader br = new BufferedReader(new FileReader(path));
        String line;
        while ((line = br.readLine()) != null) {
            // Skip comment
            if (!Character.isDigit(line.charAt(0))) { continue; }
            // Read entry
            String[] args = line.split("\\s+");
            if (args.length < 2) { throw new IllegalArgumentException("Incorrect number of whitespace separated arguments in file. Expected 3. Read: \"" + line + "\""); }
            double hz = Double.parseDouble(args[0]);
            double db = Double.parseDouble(args[1]);
            FRList.add(new FREntry(hz, db));
        }
        // Make sure FRList is non-empty
        if (FRList.isEmpty()) { throw new IllegalArgumentException("File has no entries"); }
        // make sure FRList is sorted ascending by frequency
        FRList.sort(Comparator.comparing(FREntry::hz));
    }

    /**
     * Get magnitude (in dB) at a frequency (in hz)
     * Uses interpolation if exact value isn't found
     * Precondition: list is non-empty and sorted ascending by frequency
     * @param frequency what frequency
     * @return the magnitude in dB
     */
    public double getMagnitude(double frequency) {
        // Binary search list for closest frequencies
        // If exact match exists both indexes should land on that otherwise they will be the two closest ones
        int start = 0;
        int end = FRList.size() - 1;
        // Clamp out of bounds frequencies to start or end value
        if (frequency <= FRList.get(start).hz) { end = start; }
        else if (frequency >= FRList.get(end).hz) { start = end; }
        while (end - start > 1) {
            int pivot = (start + end) / 2;
            double value = FRList.get(pivot).hz;
            if (frequency > value) { start = pivot; }
            if (frequency < value) { end = pivot; }
            if (frequency == value) { start = end = pivot; }
        }
        double result = FRList.get(start).db;
        if (start != end) {
            double lowHz = FRList.get(start).hz;
            double highHz = FRList.get(end).hz;
            // Interpolate on a log scale
            double t = Math.log(frequency / lowHz) / Math.log(highHz / lowHz);
            result += t * (FRList.get(end).db - result);
        }
        return result;
    }

    static void main() throws IOException {
        FrequencyResponse hlfr = new FrequencyResponse("Data/0db_HL_IEC60318-4.txt");
        System.out.println(hlfr.getMagnitude(300));
    }
}
