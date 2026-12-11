package bank;
/**
 * Abstrakte Oberklasse für alle Banktransaktionen.
 */
public abstract class Transaction implements CalculateBill {
    private String date;
    protected double amount;
    private String description;
    /**
     * Erstellt eine neue Transaktion.
     *
     * @param date das Datum der Transaktion
     * @param amount der Geldbetrag der Transaktion
     * @param description die Beschreibung der Transaktion
     */
public  Transaction(String date,double amount, String description ) {
    this.date = date;
    setAmount(amount);
    this.description = description;
}
// getter und setters
    public  String getDate(){return date;}
    public  void setDate(String date) {this.date = date;}
    public double getAmount() {return amount;}
    public void setAmount(double amount) {this.amount = amount;}
    public String getDescription() {return description;}
    public void setDescription(String description) {this.description = description;}
    /**
     * Gibt die Informationen der Transaktion als String zurück.
     *
     * @return die Informationen der Transaktion
     */
    @Override
    public String toString() {
        return "Date: " + date +
                ", Amount: " + calculate() +
                ", Description: " + description;
    }
    /**
     * Vergleicht diese Transaktion mit einem anderen Objekt.
     *
     * @param obj das Objekt, mit dem die Transaktion verglichen wird
     * @return true, wenn beide Objekte derselben Klasse angehören
     *         und ihre Attribute übereinstimmen, sonst false
     */

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;}
        if (obj == null || getClass() != obj.getClass()) {
            return false;}

        Transaction other = (Transaction) obj;

        return Double.compare(amount, other.amount) == 0
                && (date == null ? other.date == null : date.equals(other.date))
                && (description == null ? other.description == null : description.equals(other.description));
    }
}
