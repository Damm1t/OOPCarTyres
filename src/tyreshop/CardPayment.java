package tyreshop;

import java.io.IOException;

public final class CardPayment implements PaymentMethod {
    @Override
    public String label() {
        return "Card";
    }

    @Override
    public boolean pay(int amount, ConsoleIO io) throws IOException {
        io.line("Simulated card terminal | " + ConsoleIO.money(amount));
        io.line("1  Approve payment");
        io.line("2  Decline payment");
        io.line("0  Back to order");
        int response = io.readNumber("Terminal response", 0, 2);
        if (response == 2) {
            io.line("Card declined. You can retry or select cash.");
        }
        return response == 1;
    }
}
