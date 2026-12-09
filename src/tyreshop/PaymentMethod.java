package tyreshop;

import java.io.IOException;

/** A successful result authorises the console to place exactly one order. */
public interface PaymentMethod {
    String label();
    boolean pay(int amount, ConsoleIO io) throws IOException;
}
