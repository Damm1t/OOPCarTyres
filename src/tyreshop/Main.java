package tyreshop;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO(
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out);
        try {
            new ShopConsole(io).run();
        } catch (EOFException endOfInput) {
            io.line("\nInput closed. Any open draft was discarded. Goodbye.");
        } catch (IOException readFailure) {
            io.line("\nInput could not be read. The session has ended.");
        }
    }
}
