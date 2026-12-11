import bank.*;
import bank.exceptions.*;
import com.google.gson.*;
import java.util.List;
import java.io.IOException;


public class Main {
    public static void main(String[] args) throws IOException{
        //Teste erste Konstructor in Payment
        Payment payment1 = new Payment(
                "19.10.2026", 100.0, "Deposit");

// Teste  Payment Konstructor
        Payment payment2 = new Payment(
                "19.10.2026", -50.0, "Withdrawal", 0.05, 0.02);

// Teste  Payment kopy konstructor
        Payment payment3 = new Payment(payment2);

        //payment1.printObject();
       // payment2.printObject();
        //payment3.printObject();

        System.out.println(payment1);
        System.out.println(payment2);
        System.out.println(payment3);


        // Teste erste Konstructor in Transfer
        Transfer transfer1 = new Transfer(
                "19.10.2026", 200.0, "Miete");

        // Teste voll transfer Konstructor
        Transfer transfer2 = new Transfer(
                "19.10.2026", 75.0, "payment",
                "Omar", "Khalil");

        // Teste  Transfer kopy konstructor
        Transfer transfer3 = new Transfer(transfer2);

        //transfer1.printObject();
        //transfer2.printObject();
        //transfer3.printObject();
        System.out.println(transfer1);
        System.out.println(transfer2);
        System.out.println(transfer3);


        payment2.setAmount(-20.0);
        payment2.setIncomingInterest(1.5);

         transfer1 = new Transfer("01.11.2026", 500, "Rent", "Alice", "Bob");
         transfer2 = new Transfer("01.11.2026", 500, "Rent", "Alice", "Bob");
           transfer1 = new Transfer("01.11.2026", -500, "Rent", "Alice", "Bob");
        System.out.println(transfer1.equals(transfer2));

        Payment payment4 = new Payment(
                "19.10.2026", -50.0, "Withdrawal", 0.05, 0.02);

        Payment payment5 = new Payment(
                "19.10.2026", -50.0, "Withdrawal", 0.05, 0.02);

        System.out.println(payment4.equals(payment5));

        System.out.println("Payment calculation: " + payment2.calculate());

        System.out.println("Transfer calculation: " + transfer2.calculate());

        System.out.println("------------------------------------ ");
        System.out.println("test Private Bank : ");

        PrivateBank bank = new PrivateBank("new bank", 0.05, 0.02, "data");

        try {
            bank.createAccount("ahmed");

            System.out.println("Konto ist gestellt ");

        } catch (AccountAlreadyExistsException e) {
            System.out.println(e.getMessage());
        }

        System.out.println(bank);

        try {
            bank.createAccount("Omar");
            System.out.println("Konto ist gestellt ");


        } catch (AccountAlreadyExistsException e) {
            System.out.println("error: " + e.getMessage());
        }

// Duplikat
        try {
            bank.createAccount("ahmed");
            System.out.println("Konto ist gestellt ");


        } catch (AccountAlreadyExistsException e) {
            System.out.println("error: " + e.getMessage());
        }

        System.out.println("------------------------------------ ");
        System.out.println("test payment hinzufeugen: ");

        Payment deposit1 = new Payment("19.10.2026", 500.0, "deposit", 0.05, 0.02 );
        Payment deposit2 = new Payment("19.10.2026", 50.0, "deposit2", 0.05, 0.02 );
        Payment deposit3 = new Payment("19.10.2026", -300, "deposit3", 0.05, 0.02 );

        try {
            bank.addTransaction("ahmed", deposit1);
            bank.addTransaction("ahmed", deposit2);
            bank.addTransaction("ahmed", deposit3);

            System.out.println("Payment added");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println(bank);

        System.out.println("Ahmed's balance: " +
                bank.getAccountBalance("ahmed"));


        System.out.println("------------------------------------ ");
        System.out.println("test In und Out Transfers: ");
        IncomingTransfer incoming = new IncomingTransfer(
                "16.11.2026", 1000.0, "gehalt", "unternehmen", "Ahmed"
        );

        OutgoingTransfer outgoing = new OutgoingTransfer(
                "16.11.2026", 1200.0, "Miete", "Ahmed", "vermiete"
        );

        System.out.println("Incoming transfer: " + incoming.calculate());
        System.out.println("Outgoing transfer: " + outgoing.calculate());

        try {
            bank.addTransaction("ahmed", incoming);
            //bank.addTransaction("ahmed", outgoing);

            System.out.println("Ahmed's balance: "
                    + bank.getAccountBalance("ahmed"));

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        System.out.println("------------------------------------ ");
        System.out.println("test PrivateBankalt: ");
        PrivateBankAlt bankAlt = new PrivateBankAlt("TestBank", 0.02, 0.03);

        try {
            bankAlt.createAccount("Omar");

            Transfer incomingalt = new Transfer(
                    "16.11.2026", 1000.0, "Gehalt", "unternehmen", "Omar"
            );

            Transfer outgoingalt = new Transfer(
                    "16.11.2026", 500.0, "Miete", "Omar", "vermiete"
            );

            bankAlt.addTransaction("Omar", incomingalt);
            bankAlt.addTransaction("Omar", outgoingalt);

            System.out.println("Omar's balance: "
                    + bankAlt.getAccountBalance("Omar"));

        } catch (Exception e) {
            System.out.println(e.getMessage());

        }
        System.out.println("------------------------------------");
        System.out.println("Testing containsTransaction:");

        System.out.println("Transaction existiert: "
                + bank.containsTransaction("ahmed", incoming));

        System.out.println("Transaction existiert nicht: "
                + bank.containsTransaction("ahmed", outgoing));


        System.out.println("------------------------------------");
        System.out.println("Test removeTransaction:");

        try {
            bank.removeTransaction("ahmed", incoming);

            System.out.println("After remove: "
                    + bank.containsTransaction("ahmed", incoming));

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        System.out.println("------------------------------------");
        System.out.println("Test getTransactions:");

        List<Transaction> transactions = bank.getTransactions("ahmed");

        for (Transaction t : transactions) {
            System.out.println(t);
        }
        System.out.println("------------------------------------");
        System.out.println("Test getTransactionsSorted:");

        List<Transaction> sortedTransactions =
                bank.getTransactionsSorted("ahmed", true);

        for (Transaction t : sortedTransactions) {
            System.out.println(t.calculate());
        }
        System.out.println("------------------------------------");
        System.out.println("Test getTransactionsByType:");

        System.out.println("Positive");

        List<Transaction> positiveTransactions =
                bank.getTransactionsByType("ahmed", true);

        for (Transaction t : positiveTransactions) {
            System.out.println(t.calculate());
        }

        System.out.println("Negative");

        List<Transaction> negativeTransactions =
                bank.getTransactionsByType("ahmed", false);

        for (Transaction t : negativeTransactions) {
            System.out.println(t.calculate());
        }



        System.out.println("------------------------------------");
        System.out.println("Test TransactionAlreadyExistException:");

        try {
            bank.addTransaction("ahmed", outgoing);
            bank.addTransaction("ahmed", outgoing);

        } catch (TransactionAlreadyExistException e) {
            System.out.println("Exception caught: " + e.getMessage());
        }
        catch (AccountDoesNotExistException e) {
            System.out.println("Account error: " + e.getMessage());

        } catch (TransactionAttributeException e) {
            System.out.println("Transaction error: " + e.getMessage());
        }
        System.out.println("------------------------------------");
        System.out.println("Test AccountDoesNotExistException:");

        try {
            bank.addTransaction("Khalil", outgoing);

        } catch (AccountDoesNotExistException e) {
            System.out.println("Exception error: " + e.getMessage());

        } catch (TransactionAlreadyExistException e) {
            System.out.println(e.getMessage());

        } catch (TransactionAttributeException e) {
            System.out.println(e.getMessage());
        }
        System.out.println("------------------------------------");
        System.out.println("Test TransactionDoesNotExistException:");
        Transfer deposit0 = new Transfer(
                "16.11.2026", 100.0, "nicht da", "ahmed", "shop"
        );
        try {
            bank.removeTransaction("ahmed", deposit0);

        } catch (AccountDoesNotExistException e) {
            System.out.println(e.getMessage());

        } catch (TransactionDoesNotExistException e) {
            System.out.println("Exception caught: " + e.getMessage());
        }

        System.out.println("------------------------------------");
        System.out.println("Test equal:");

        PrivateBank bank1 = new PrivateBank("TestBank", 0.02, 0.03, "data1");
        PrivateBank bank2 = new PrivateBank("TestBank", 0.02, 0.03, "data2");
        PrivateBank bank3 = new PrivateBank("OtherBank", 0.02, 0.03, "data3");

        System.out.println("banks equal? " + bank1.equals(bank2));
        System.out.println("banks 1, 3 equal? " + bank1.equals(bank3));

        System.out.println("------------------------------------");
        System.out.println("Testing TransactionAttributeException:");

// Test 1: Ungültiger Transfer-Betrag
        Transfer invalidTransfer = new Transfer(
                "16.11.2026", -100.0, "nicht gültig transfer", "ahmed", "shop"
        );

        try {
            bank.addTransaction("ahmed", invalidTransfer);
        } catch (AccountDoesNotExistException |
                 TransactionAlreadyExistException |
                 TransactionAttributeException e) {
            System.out.println("Transfer test: " + e.getMessage());
        }

// Test 2: Ungültiger Payment-Zinssatz
        Payment invalidPayment = new Payment(
                "16.11.2026", 100.0, "nicht gültig payment", 1.0, 0.02
        );

        try {
            bank.addTransaction("ahmed", invalidPayment);
        } catch (AccountDoesNotExistException |
                 TransactionAlreadyExistException |
                 TransactionAttributeException e) {
            System.out.println("Payment test: " + e.getMessage());
        }

        System.out.println("------------------------------------");
        System.out.println("test Praktikum 4");

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new bank.TransactionSerializer())
                .setPrettyPrinting()
                .create();

        Payment p = new Payment("10.01.1988", 1500, "Deposit; 1500", 0.025, 0.05);
        String json = gson.toJson(p, Transaction.class);
        System.out.println(json);
        System.out.println(gson.fromJson(json, Transaction.class).equals(p));


        System.out.println("------------------------------------");
        System.out.println("Test Payment zu Omar:");

        Payment omarPayment = new Payment("01.12.2026", 250, "einzahlung omar", 0.05, 0.02);

        try {
            bank.addTransaction("Omar", omarPayment);
            System.out.println("Payment zu Omar hinzugefügt");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        System.out.println("Omar Transaktionen: " + bank.getTransactions("Omar"));
        System.out.println("Omar Kontostand: " + bank.getAccountBalance("Omar"));
    }




}

