package tyreshop;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.PrintStream;
import java.text.NumberFormat;
import java.util.Locale;

public final class ConsoleIO {
    private final BufferedReader input;
    private final PrintStream output;

    public ConsoleIO(BufferedReader input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    public void line(String message) {
        output.println(message);
    }

    public static String money(int amount) {
        return NumberFormat.getIntegerInstance(Locale.US).format(amount) + " UZS";
    }

    public int readNumber(String prompt, int min, int max) throws IOException {
        while (true) {
            output.print(prompt + " > ");
            output.flush();
            String raw = input.readLine();
            if (raw == null) {
                throw new EOFException();
            }
            String entry = raw.strip();
            if (entry.matches("[0-9]+")) {
                try {
                    int value = Integer.parseInt(entry);
                    if (value >= min && value <= max) {
                        return value;
                    }
                } catch (NumberFormatException ignored) {
                    // Oversized entries get the same range guidance as other invalid input.
                }
            }
            line("Please enter a whole number from " + min + " to " + max + ".");
        }
    }
}
