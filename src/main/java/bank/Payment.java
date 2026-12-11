package bank;
// Payment in Bank system represntieren

/**
 * Die Klasse Payment stellt eine Zahlung dar.
 * Eine Zahlung kann zum Beispiel eine Einzahlung oder eine Auszahlung sein.
 */
public class Payment extends Transaction {

    // gemeinsam attribute
    //private String date;
    // amount kann positiv für einzahlung oder negativ für auszahlung
    //private double amount;
   // private String description;
// interest rate von ein und aus zahlung
    private double incomingInterest;
    private double outgoingInterest;

    /**
     * Erstellt eine Zahlung mit Datum, Betrag und Beschreibung.
     *
     * @param date das Datum der Zahlung
     * @param amount der Betrag der Zahlung
     * @param description die Beschreibung der Zahlung
     */
    public Payment(String date, double amount, String description) {
        super(date, amount, description);
    }
    /**
     * Erstellt eine Zahlung mit allen Attributen.
     * Der parent Konstruktor wird hier verwendet.
     *
     * @param date das Datum der Zahlung
     * @param amount der Betrag der Zahlung
     * @param description die Beschreibung der Zahlung
     * @param incomingInterest der Zinssatz für eingehende Zahlungen
     * @param outgoingInterest der Zinssatz für ausgehende Zahlungen
     */
    public Payment(String date, double amount, String description,
                   double incomingInterest, double outgoingInterest) {
        super(date, amount, description);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    public void setIncomingInterest(double incomingInterest) {
        if (incomingInterest >= 0 && incomingInterest <= 1) {
            this.incomingInterest = incomingInterest;
        } else {
            System.out.println("Wert nicht gültig interestrate muss zwischen 1 und 0 sein .");
        }
    }

             public void setOutgoingInterest(double outgoingInterest) {
        if (outgoingInterest >= 0 && outgoingInterest <= 1) {
            this.outgoingInterest = outgoingInterest;
        } else {
            System.out.println("Wert nicht gültig interestrate muss zwischen 1 und 0 sein .");
        }
    }

    public double getIncomingInterest() {return incomingInterest;}
                     public double getOutgoingInterest() {return outgoingInterest;}

       // public String getDate() {return date;}
     //public void setDate(String date) {this.date = date;}

    //public double getAmount() {return amount;}

     // public void setAmount(double amount) {this.amount = amount;}
   //  public String getDescription() {return description;}
    //public void setDescription(String description) {this.description = description;}

    /**
     * Erstellt eine neue Zahlung mit den Werten einer anderen Zahlung.
     *
     * @param original die Zahlung, deren Werte übernommen werden
     */
    public Payment(Payment original) {
        this(original.getDate(), original.getAmount(), original.getDescription(),
                original.incomingInterest, original.outgoingInterest);
    }

    public void printObject() {
        System.out.println("Date: " + getDate());
        System.out.println("Amount: " + getAmount());
        System.out.println("Description: " + getDescription());
        System.out.println("Incoming Interest: " + incomingInterest);
        System.out.println("Outgoing Interest: " + outgoingInterest);
    }

    @Override
    public double calculate() {

        if (getAmount() > 0) {
            return getAmount() - (getAmount() * incomingInterest);
        } else if (getAmount() < 0) {
            return getAmount() + (getAmount() * outgoingInterest);
        }

        return 0;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Incoming Interest: " + incomingInterest +
                ", Outgoing Interest: " + outgoingInterest +
                ", Calculated Amount: " + calculate();
    }

    @Override
    public boolean equals(Object obj) {

        if (!super.equals(obj)) {
            return false;
        }

        Payment other = (Payment) obj;

        return Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare(outgoingInterest, other.outgoingInterest) == 0;
    }
}
