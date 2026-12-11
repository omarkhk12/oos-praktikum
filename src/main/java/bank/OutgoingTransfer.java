package bank;

/**
 * Repräsentiert einen ausgehenden Geldtransfer.
 * Der Betrag wird vom Kontostand abgezogen.
 */
public class OutgoingTransfer extends Transfer {

    public OutgoingTransfer(String date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    @Override
    public double calculate() {
        return -getAmount();
    }
}