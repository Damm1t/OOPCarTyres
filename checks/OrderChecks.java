import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import tyreshop.ConsoleIO;
import tyreshop.ShopConsole;

/** Standalone regression checks. Run with the commands in src/resources/README.md. */
public final class OrderChecks {
    private static int sessions;

    public static void main(String[] args) throws Exception {
        int catalogueCases = PricingChecks.runAll();
        checkEditing();
        checkCheckout();
        checkInputAndCancellation();
        checkDeclineCancelAndRestart();
        System.out.println("PASS | " + catalogueCases + " catalogue combinations and " + sessions
                + " console sessions, including payment, undo and input recovery.");
    }

    private static final String START = "1 1 1 2 ";
    private static final String CANCEL = "0 1 0";

    private static void checkEditing() throws Exception {
        String log = run(START + "1 2 1 3 5 5 5 " + CANCEL);
        sequence(log, "Total: 840,000", "Total: 910,000", "Total: 930,000",
                "Last change undone.", "Total: 910,000", "Last change undone.", "Total: 840,000",
                "There is no change to undo.");
        log = run(START + "2 2 5 5 " + CANCEL);
        sequence(log, "Total: 890,000", "Total: 840,000", "Last change undone.",
                "Total: 890,000", "Last change undone.", "Total: 840,000");
        log = run(START + "2 4 3 3 5 5 5 " + CANCEL);
        sequence(log, "Total: 890,000", "Total: 1,120,000", "Total: 2,800,000",
                "Last change undone.", "Total: 1,120,000", "Last change undone.", "Total: 890,000");
        log = run(START + "2 1 1 3 2 4 1 1 0 3 0 4 0 5 5 " + CANCEL);
        require(count(log, "Order unchanged.") == 6, "No-op selections");
        sequence(log, "Last change undone.", "Total: 840,000", "There is no change to undo.");
        log = run(START + "1 2 1 1 5 " + CANCEL);
        sequence(log, "Total: 910,000", "Total: 840,000", "Last change undone.", "Total: 910,000");
        log = run(START + "2 0 0 5 " + CANCEL);
        sequence(log, "Confirm", "Total: 890,000", "Last change undone.", "Total: 840,000");
    }

    private static void checkCheckout() throws Exception {
        String log = run(START + "6 2 2 6 1 839999 1000000 0");
        sequence(log, "Card declined", "Order still open", "1 UZS short", "Change due: 160,000 UZS",
                "ORDER PLACED | TY-0001", "Paid by Cash: 840,000 UZS");
        require(count(log, "ORDER PLACED") == 1, "Decline cannot place an order");
        log = run(START + "6 0 6 1 0 6 2 0 6 2 1 0");
        require(count(log, "ORDER PLACED") == 1, "Checkout backtracking");
        sequence(log, "TY-0001", "Paid by Card: 840,000 UZS");
        log = run(START + "6 1 840000 1 2 2 4 1 3 2 6 2 1 0");
        sequence(log, "Change due: 0 UZS", "TY-0001", "TY-0002", "Paid by Card: 2,680,000 UZS");
        log = run(START + "2 0 1 " + START + "5 6 2 1 0");
        sequence(log, "Order cancelled", "Order started", "There is no change to undo", "TY-0001");
        require(!log.contains("TY-0002"), "Cancelled drafts do not consume receipt numbers");
        log = run(START + "6 1 2147483647 0");
        sequence(log, "Change due: 2,146,643,647 UZS", "TY-0001");
    }

    private static void checkDeclineCancelAndRestart() throws Exception {
        String firstOrder = START + "6 2 2 0 1 ";
        String newOrder = "1 1 1 1 6 2 1 0";
        String log = run(firstOrder + newOrder);
        sequence(log, "Card declined", "Order still open", "Order cancelled",
                "Order started", "ORDER PLACED | TY-0001", "Paid by Card: 420,000 UZS");
        require(count(log, "ORDER PLACED |") == 1, "Issue a receipt only for the successful new order");
    }

    private static void checkInputAndCancellation() throws Exception {
        String log = run("x -1 1 4 1 bad 1 0 0");
        require(count(log, "Please enter a whole number") == 4, "Invalid menu input");
        sequence(log, "Setup cancelled.", "Goodbye.");
        for (String draft : new String[]{"1 0 0", "1 1 0 0", "1 1 1 0 0"}) {
            log = run(draft);
            sequence(log, "Setup cancelled.", "Goodbye.");
            require(!log.contains("Order started"), "Cancelled setup");
        }
        log = run("1 1 1 6 5 6 1 12345678901234567890 1.5 0 0 1 0");
        require(count(log, "Please enter a whole number") == 3, "Quantity, overflow and decimals");
        require(!log.contains("ORDER PLACED"), "Invalid payments cannot place orders");
        log = run(START + "2 6 2 2 5 6 2 1 0");
        sequence(log, "Card declined", "Last change undone", "Paid by Card: 840,000 UZS");
    }

    private static String run(String tokens) throws Exception {
        String data = tokens.strip().replace(" ", "\n") + "\n";
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream out = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            new ShopConsole(new ConsoleIO(new BufferedReader(new StringReader(data)), out)).run();
        }
        sessions++;
        return captured.toString(StandardCharsets.UTF_8);
    }

    private static void sequence(String output, String... snippets) {
        int at = 0;
        for (String snippet : snippets) {
            int found = output.indexOf(snippet, at);
            require(found >= 0, "Missing or out of order: " + snippet);
            at = found + snippet.length();
        }
    }

    private static int count(String text, String needle) {
        return (text.length() - text.replace(needle, "").length()) / needle.length();
    }

    private static void require(boolean ok, String detail) {
        if (!ok) {
            throw new AssertionError(detail);
        }
    }
}
