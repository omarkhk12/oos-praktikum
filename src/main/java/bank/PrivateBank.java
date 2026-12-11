package bank;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;

import bank.exceptions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repräsentiert eine Privatbank, die Konten und deren Transaktionen verwaltet.
 * Die Bank berechnet Kontostände und ermöglicht das Verwalten von Transaktionen.
 */

public class PrivateBank implements Bank {

    private String name;
    private double incomingInterest;
    private double outgoingInterest;
    private Map<String, List<Transaction>> accountsToTransactions = new HashMap<>();
    private String directoryName;   //neu


    public PrivateBank(String name, double incomingInterest, double outgoingInterest, String directoryName)throws IOException {
        this.name = name;
        this.incomingInterest = incomingInterest;
        this.outgoingInterest = outgoingInterest;
        this.directoryName = directoryName; // neu
        readAccounts();  // neu
    }
    public String getName (){ return  name;}
    public void setName(String name) {this.name = name;}
    public  double getIncomingInterest (){return  incomingInterest;}
    public void setIncomingInterest (double incomingInterest) {this.incomingInterest = incomingInterest;}
    public double getOutgoingInterest (){return outgoingInterest;}
    public void setOutgoingInterest (double outgoingInterest) {this.outgoingInterest = outgoingInterest;}
    public String getDirectoryName() { return directoryName; }
    public void setDirectoryName(String directoryName) {  this.directoryName = directoryName; }
    public PrivateBank(PrivateBank ori) throws IOException{
        this.name = ori.name;
        this.incomingInterest = ori.incomingInterest;
        this.outgoingInterest = ori.outgoingInterest;
        this.directoryName = ori.directoryName;  // neu
        readAccounts();  // neu
    }
    /**
     * Gibt die Eigenschaften der Bank als Text zurück.
     */
    @Override
    public String toString() {
        return "private Bank {" +
                "name : " + name + " / " +
                ", Incoming Interest: " + incomingInterest +
                ", Outgoing Interest: " + outgoingInterest +
                ", accountsToTransactions: " + accountsToTransactions + "}";
    }
    /**
     * Überprüft, ob zwei Privatbanken dieselben Eigenschaften besitzen.
     *
     * @param obj das Objekt, mit dem diese Bank verglichen wird
     * @return true, wenn beide Banken gleich sind, sonst false
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;}
        if (obj == null || getClass() != obj.getClass()) {
            return false;}

        PrivateBank other = (PrivateBank) obj;

        return name.equals(other.name)
                && Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare (outgoingInterest, other.outgoingInterest) == 0
                && accountsToTransactions.equals(other.accountsToTransactions);
    }
    /**
     * Erstellt ein neues Konto ohne Transaktionen.
     *
     * @param account Name des neuen Kontos
     * @throws AccountAlreadyExistsException wenn das Konto bereits existiert
     */
    @Override
    public void createAccount(String account) throws AccountAlreadyExistsException , IOException{
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("das Konto schon existiert");
        }
        accountsToTransactions.put(account, new ArrayList<>());
        writeAccount(account);
    }
    /**
     * Fügt einem bestehenden Konto eine neue Transaktion hinzu.
     *
     * @param account Name des Kontos
     * @param transactions hinzuzufügende Transaktion
     * @throws TransactionAlreadyExistException wenn die Transaktion bereits existiert
     * @throws AccountDoesNotExistException wenn das Konto nicht existiert
     * @throws TransactionAttributeException wenn die Transaktion ungültige Attribute besitzt
     */
    @Override
    public void createAccount(String account, List<Transaction> transactions) throws AccountAlreadyExistsException, TransactionAlreadyExistException, TransactionAttributeException, IOException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("das Konto schon existiert ");
        }
        List<Transaction> newTransactions = new ArrayList<>();

        for (Transaction transaction : transactions) {
            if (newTransactions.contains(transaction)) {
                throw new TransactionAlreadyExistException("Transaction existiert");
            }

            newTransactions.add(transaction);
        }
        for (Transaction transaction : transactions) {

            if (transaction instanceof Payment) {
                Payment payment = (Payment) transaction;

                if (payment.getIncomingInterest() < 0 || payment.getIncomingInterest() > 1 ||
                        payment.getOutgoingInterest() < 0 || payment.getOutgoingInterest() > 1) {

                    throw new TransactionAttributeException(" payment interest nicht gültig");
                }
            }

            if (transaction instanceof Transfer) {
                if (transaction.getAmount() <= 0) {
                    throw new TransactionAttributeException("transfer amount nicht gültig");
                }
            }
        }
        accountsToTransactions.put(account, newTransactions);
        writeAccount(account);
    }
    /**
     * Fügt einem bestehenden Konto eine neue Transaktion hinzu.
     *
     * @param account Name des Kontos
     * @param transaction hinzuzufügende Transaktion
     * @throws TransactionAlreadyExistException wenn die Transaktion bereits existiert
     * @throws AccountDoesNotExistException wenn das Konto nicht existiert
     * @throws TransactionAttributeException wenn die Transaktion ungültige Attribute besitzt
     */
    @Override
    public void addTransaction(String account, Transaction transaction) throws TransactionAlreadyExistException, AccountDoesNotExistException, TransactionAttributeException, IOException {
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht ");
        }
        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;

            payment.setIncomingInterest(incomingInterest);
            payment.setOutgoingInterest(outgoingInterest);
        }
        if (accountsToTransactions.get(account).contains(transaction)) {
            throw new TransactionAlreadyExistException("Transaction existiert");
        }
        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;

            if (payment.getIncomingInterest() < 0 || payment.getIncomingInterest() > 1 ||
                    payment.getOutgoingInterest() < 0 || payment.getOutgoingInterest() > 1) {

                throw new TransactionAttributeException(" payment nicht gültig");
            }
        }

        if (transaction instanceof Transfer) {
            if (transaction.getAmount() <= 0) {
                throw new TransactionAttributeException(" transfer nicht gültig");
            }
        }

        accountsToTransactions.get(account).add(transaction);
        writeAccount(account);
    }
    /**
     * Entfernt eine Transaktion aus einem Konto.
     *
     * @param account Name des Kontos
     * @param transaction zu entfernende Transaktion
     * @throws AccountDoesNotExistException wenn das Konto nicht existiert
     * @throws TransactionDoesNotExistException wenn die Transaktion nicht existiert
     */
    @Override
    public void removeTransaction(String account, Transaction transaction) throws AccountDoesNotExistException, TransactionDoesNotExistException, IOException {
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Konto existiert nicht");
        }

        if (!accountsToTransactions.get(account).contains(transaction)) {
            throw new TransactionDoesNotExistException("Transaction existiert nicht");
        }
        accountsToTransactions.get(account).remove(transaction);
        writeAccount(account);
    }
    /**
     * Überprüft, ob ein Konto eine bestimmte Transaktion enthält.
     *
     * @param account Name des Kontos
     * @param transaction gesuchte Transaktion
     * @return true, wenn die Transaktion vorhanden ist, sonst false
     */
    @Override
    public boolean containsTransaction(String account, Transaction transaction) {
        if (!accountsToTransactions.containsKey(account)) {
            return false;
        }
        return accountsToTransactions.get(account).contains(transaction);
    }
    /**
     * Berechnet den aktuellen Kontostand anhand aller Transaktionen.
     *
     * @param account Name des Kontos
     * @return aktueller Kontostand
     */
    @Override
    public double getAccountBalance(String account) {
        double balance = 0.0;

        for (Transaction transaction : accountsToTransactions.get(account)) {
            balance += transaction.calculate();
        }

        return balance;
    }
    /**
     * Gibt alle Transaktionen eines Kontos zurück.
     *
     * @param account Name des Kontos
     * @return Liste aller Transaktionen
     */
    @Override
    public List<Transaction> getTransactions(String account) {
        return new ArrayList<>(accountsToTransactions.get(account));
    }
    /**
     * Gibt die Transaktionen eines Kontos sortiert nach ihrem Betrag zurück.
     *
     * @param account Name des Kontos
     * @param asc true für aufsteigende, false für absteigende Sortierung
     * @return sortierte Liste der Transaktionen
     */
    @Override
    public List<Transaction> getTransactionsSorted(String account, boolean asc) {
        List<Transaction> sortedTransactions = getTransactions(account);

        sortedTransactions.sort((t1, t2) ->
                Double.compare(t1.calculate(), t2.calculate()));

        if (!asc) {
            java.util.Collections.reverse(sortedTransactions);
        }

        return sortedTransactions;
    }
    /**
     * Gibt die positiven oder negativen Transaktionen eines Kontos zurück.
     *
     * @param account Name des Kontos
     * @param positive true für positive, false für negative Transaktionen
     * @return gefilterte Liste der Transaktionen
     */
    @Override
    public List<Transaction> getTransactionsByType(String account, boolean positive) {
        List<Transaction> result = new ArrayList<>();

        for (Transaction transaction : accountsToTransactions.get(account)) {
            if (positive && transaction.calculate() > 0) {
                result.add(transaction);
            } else if (!positive && transaction.calculate() < 0) {
                result.add(transaction);
            }
        }

        return result;

    }
    /**
     * Speichert ein Konto als JSON-Datei im Ordner directoryName.
     *
     * @param account Name des Kontos
     * @throws IOException wenn die Datei nicht geschrieben werden kann
     */
    private void writeAccount(String account) throws IOException {
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new TransactionSerializer())
                .setPrettyPrinting()
                .create();

        File directory = new File(directoryName);
        directory.mkdirs();

        FileWriter writer = new FileWriter(new File(directory, account + ".json"));
        Type listType = new TypeToken<List<Transaction>>() {}.getType();
        gson.toJson(accountsToTransactions.get(account), listType, writer);
        writer.close();
    }
    /**
     * Liest alle Konten aus dem Ordner directoryName und speichert sie in accountsToTransactions.
     *
     * @throws IOException wenn eine Datei nicht gelesen werden kann
     */
    private void readAccounts() throws IOException {
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(Transaction.class, new TransactionSerializer())
                .create();

        File directory = new File(directoryName);
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        Type listType = new TypeToken<List<Transaction>>() {}.getType();
        for (File file : files) {
            if (file.getName().endsWith(".json")) {
                String account = file.getName().replace(".json", "");
                FileReader reader = new FileReader(file);
                List<Transaction> transactions = gson.fromJson(reader, listType);
                reader.close();
                accountsToTransactions.put(account, transactions);
            }
        }
    }
}
