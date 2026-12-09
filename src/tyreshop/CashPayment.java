package tyreshop;

import java.io.IOException;

public final class CashPayment implements PaymentMethod {
    @Override
    public String label() {
        return "Cash";
    }

    @Override
    public boolean pay(int amount, ConsoleIO io) throws IOException {
        io.line("Cash simulation. Enter whole UZS without separators, or 0 to go back.");
        while (true) {
            int tendered = io.readNumber("Cash tendered", 0, Integer.MAX_VALUE);
            if (tendered == 0) {
                return false;
            }
            if (tendered >= amount) {
                io.line("Cash accepted. Change due: " + ConsoleIO.money(tendered - amount) + ".");
                return true;
            }
            io.line("That is " + ConsoleIO.money(amount - tendered)
                    + " short. Enter the full tendered amount to retry.");
        }
    }
}
