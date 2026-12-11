package bank;

/**
 * Repräsentiert einen eingehenden Geldtransfer.
 * Der Betrag wird dem Kontostand hinzugefügt.
 */
public class IncomingTransfer extends Transfer {

    public IncomingTransfer(String date, double amount, String description,
                            String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    @Override
    public double calculate() {
        return getAmount();
    }
}