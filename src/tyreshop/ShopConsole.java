package tyreshop;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

import static tyreshop.ConsoleIO.money;

public final class ShopConsole {
    private final ConsoleIO io;
    private int nextOrderNumber = 1;

    public ShopConsole(ConsoleIO io) {
        this.io = io;
    }

    public void run() throws IOException {
        io.line("TYRE SHOP");
        io.line("Configure up to " + TyreOrder.MAX_QUANTITY + " matching car tyres. All prices are in UZS.");
        while (true) {
            io.line("\n1  Start an order");
            io.line("0  Exit");
            if (io.readNumber("Choose an action", 0, 1) == 0) {
                io.line("Goodbye.");
                return;
            }
            TyreOrder order = startOrder();
            if (order == null) {
                io.line("Setup cancelled.");
            } else {
                edit(order);
            }
        }
    }

    private TyreOrder startOrder() throws IOException {
        io.line("\nCHOOSE A TYRE RANGE");
        Season[] ranges = Season.values();
        for (int index = 0; index < ranges.length; index++) {
            Season range = ranges[index];
            io.line((index + 1) + "  " + range.label() + " | from " + money(range.basePrice()) + " each");
        }
        io.line("0  Cancel setup");
        int choice = io.readNumber("Tyre range", 0, ranges.length);
        if (choice == 0) {
            return null;
        }
        Season season = ranges[choice - 1];
        io.line(season.label() + " selected. Base price: " + money(season.basePrice()) + " per tyre.");
        TyreSize size = chooseSize(season, "Cancel setup");
        if (size == null) {
            return null;
        }
        TyreOrder.Builder builder = new TyreOrder.Builder(season, size);
        io.line(size.label() + " selected. Price before extras: " + money(builder.build().unitPrice()) + " each.");
        int quantity = chooseQuantity("Cancel setup");
        return quantity == 0 ? null : builder.quantity(quantity).build();
    }

    private TyreSize chooseSize(Season season, String backLabel) throws IOException {
        io.line("\nTYRE SIZE | base tyre before extras");
        TyreSize[] sizes = TyreSize.values();
        for (int index = 0; index < sizes.length; index++) {
            TyreSize size = sizes[index];
            Tyre base = new StockTyre(season, size);
            io.line((index + 1) + "  " + size.label() + " | " + money(base.unitPrice()) + " each");
        }
        io.line("0  " + backLabel);
        int selection = io.readNumber("Tyre size", 0, sizes.length);
        return selection == 0 ? null : sizes[selection - 1];
    }

    private int chooseQuantity(String backLabel) throws IOException {
        io.line("Enter a quantity from 1 to " + TyreOrder.MAX_QUANTITY + ". 0 = " + backLabel + ".");
        return io.readNumber("Quantity", 0, TyreOrder.MAX_QUANTITY);
    }

    private void edit(TyreOrder order) throws IOException {
        Deque<TyreOrder> history = new ArrayDeque<>();
        io.line("\nOrder started.");
        while (true) {
            display(order);
            io.line("1  Change fitting package");
            io.line("2  " + (order.isCovered() ? "Remove" : "Add") + " puncture cover"
                    + " (" + money(CoveredTyre.FEE) + " per tyre)");
            io.line("3  Change quantity");
            io.line("4  Change tyre size");
            io.line("5  Undo last change");
            io.line("6  Review and pay");
            io.line("0  Cancel order");
            int selection = io.readNumber("Order action", 0, 6);
            TyreOrder updated = order;
            switch (selection) {
                case 0 -> {
                    io.line("Cancel this order?  1  Yes, cancel    0  Keep editing");
                    if (io.readNumber("Confirm", 0, 1) == 1) {
                        io.line("Order cancelled. No payment taken.");
                        return;
                    }
                }
                case 1 -> updated = changeFitting(order);
                case 2 -> updated = order.toBuilder().covered(!order.isCovered()).build();
                case 3 -> {
                    int quantity = chooseQuantity("Back to order");
                    if (quantity != 0 && quantity != order.quantity()) {
                        updated = order.toBuilder().quantity(quantity).build();
                    }
                }
                case 4 -> {
                    TyreSize size = chooseSize(order.season(), "Back to order");
                    if (size != null && size != order.size()) {
                        updated = order.toBuilder().size(size).build();
                    }
                }
                case 5 -> {
                    if (history.isEmpty()) {
                        io.line("There is no change to undo.");
                    } else {
                        order = history.pop();
                        io.line("Last change undone. Previous selection and price restored.");
                    }
                }
                case 6 -> {
                    if (checkout(order)) {
                        return;
                    }
                }
                default -> throw new AssertionError("Choice was validated by ConsoleIO.");
            }
            if (selection >= 1 && selection <= 4) {
                if (updated == order) {
                    io.line("Order unchanged.");
                } else {
                    history.push(order);
                    order = updated;
                    io.line("Order updated.");
                }
            }
        }
    }

    private TyreOrder changeFitting(TyreOrder order) throws IOException {
        io.line("\nFITTING | choose one package per tyre");
        Fitting[] packages = Fitting.values();
        for (int index = 0; index < packages.length; index++) {
            Fitting item = packages[index];
            String current = item == order.fitting() ? " [current]" : "";
            io.line((index + 1) + "  " + item.label() + " | " + money(item.fee()) + current);
        }
        io.line("0  Back to order");
        int selection = io.readNumber("Fitting package", 0, packages.length);
        if (selection == 0 || packages[selection - 1] == order.fitting()) {
            return order;
        }
        return order.toBuilder().fitting(packages[selection - 1]).build();
    }

    private void display(TyreOrder order) {
        io.line("\n" + order.description());
        if (order.fitting() == Fitting.SUPPLY_ONLY) {
            io.line("Fitting: supply only");
        }
        if (!order.isCovered()) {
            io.line("Puncture cover: none");
        }
        io.line("Unit price: " + money(order.unitPrice()) + "  |  Quantity: " + order.quantity()
                + "  |  Total: " + money(order.total()));
    }

    private boolean checkout(TyreOrder order) throws IOException {
        io.line("\nCHECKOUT | review before placing your order");
        display(order);
        PaymentMethod[] methods = {new CashPayment(), new CardPayment()};
        for (int index = 0; index < methods.length; index++) {
            io.line((index + 1) + "  Pay by " + methods[index].label().toLowerCase(Locale.ROOT));
        }
        io.line("0  Back to order");
        int selection = io.readNumber("Payment method", 0, methods.length);
        if (selection == 0) {
            return false;
        }
        PaymentMethod method = methods[selection - 1];
        if (!method.pay(order.total(), io)) {
            io.line("Order still open. No payment taken.");
            return false;
        }
        io.line(String.format(Locale.ROOT, "\nORDER PLACED | TY-%04d", nextOrderNumber++));
        display(order);
        io.line("Paid by " + method.label() + ": " + money(order.total()) + ". Thank you.");
        return true;
    }
}
