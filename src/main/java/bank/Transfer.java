package bank;
/**
 * Die Klasse Transfer stellt eine Überweisung dar.
 * Dabei werden unter anderem der Absender und der Empfänger gespeichert.
 */
public class Transfer extends Transaction {
    //private String date;
    //private double amount;
   // private String description;
 // wer ist Absender und wer ist der Empfänger
    private String sender;
    private String recipient;

    /**
     * Erstellt eine Überweisung mit Datum, Betrag und Beschreibung.
     *
     * @param date das Datum der Überweisung
     * @param amount der Betrag der Überweisung
     * @param description die Beschreibung der Überweisung
     */
    public Transfer(String date, double amount, String description) {
super(date, amount, description) ;
        //setAmount(amount); // Amount in Transfer muss positiv sein
       // this.description = description;
    }
    /**
     * Erstellt eine Überweisung mit allen Attributen.
     * Der erste Konstruktor wird für die gemeinsamen Attribute verwendet.
     *
     * @param date das Datum der Überweisung
     * @param amount der Betrag der Überweisung
     * @param description die Beschreibung der Überweisung
     * @param sender der Absender der Überweisung
     * @param recipient der Empfänger der Überweisung
     */
    public Transfer(String date, double amount, String description,
                    String sender, String recipient) {
        this(date, amount, description);
        this.sender = sender;
        this.recipient = recipient;
    }
    @Override
    public void setAmount(double amount) {
        if (amount > 0) {
            this.amount = amount;
        } else {
            System.out.println("Wert nicht gültig, Amount muss positiv sein.");
        }
    }
    /**
     * Erstellt eine neue Überweisung mit den Werten einer anderen Überweisung.
     *
     * @param original die Überweisung, deren Werte kopiert werden
     */
    public Transfer(Transfer original) {
        this(original.getDate(), original.getAmount(), original.getDescription(),
                original.sender, original.recipient);
    }

    //  public String getDate() {
     //   return date;
   // }

          //public void setDate(String date) {
       // this.date = date;
  //  }

   //  public double getAmount() {
       // return amount;
  //  }

      //  public String getDescription() {
       // return description;
  //  }
  //  public void setDescription(String description) {
      //  this.description = description;
  //  }

    public String getSender() {
        return sender;
    }

     public void setSender(String sender) {
        this.sender = sender;
    }
      public String getRecipient() {
        return recipient;
    }
     public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
// Ausgabe von werte
    public void printObject() {
        System.out.println("Date: " + getDate());
        System.out.println("Amount: " + getAmount());
        System.out.println("Description: " + getDescription());
        System.out.println("Sender: " + sender);
        System.out.println("Recipient: " + recipient);
    }

    @Override
    public double calculate() {
        return getAmount();
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Sender: " + sender +
                ", Recipient: " + recipient +
                ", Calculated Amount: " + calculate();
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }

        Transfer other = (Transfer) obj;

        return (sender == null ? other.sender == null : sender.equals(other.sender))
                && (recipient == null ? other.recipient == null : recipient.equals(other.recipient));
    }
}
