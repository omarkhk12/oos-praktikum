package bank;

import bank.exceptions.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PrivateBankAlt implements Bank  {

    private String name;
    private double incomingInterest;
    private double outgoingInterest;

    private Map<String, List<Transaction>> accountsToTransactions = new HashMap<>();


    public PrivateBankAlt(String name, double incomingInterest, double outgoingInterest) {
        this.name = name;
        this.incomingInterest = incomingInterest;
        this.outgoingInterest = outgoingInterest;
    }
    public String getName (){ return  name;}
    public void setName(String name) {this.name = name;}
    public  double getIncomingInterest (){return  incomingInterest;}
    public void setIncomingInterest (double incomingInterest) {this.incomingInterest = incomingInterest;}
    public double getOutgoingInterest (){return outgoingInterest;}
    public void setOutgoingInterest (double outgoingInterest) {this.outgoingInterest = outgoingInterest;}

    public PrivateBankAlt(PrivateBankAlt ori) {
        this.name = ori.name;
        this.incomingInterest = ori.incomingInterest;
        this.outgoingInterest = ori.outgoingInterest;}

    @Override
    public String toString() {
        return "private Bank {" +
                "name : " + name + " / " +
                ", Incoming Interest: " + incomingInterest +
                ", Outgoing Interest: " + outgoingInterest +
                ", accountsToTransactions: " + accountsToTransactions + "}";
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;}
        if (obj == null || getClass() != obj.getClass()) {
            return false;}

        PrivateBankAlt other = (PrivateBankAlt) obj;

        return name.equals(other.name)
                && Double.compare(incomingInterest, other.incomingInterest) == 0
                && Double.compare (outgoingInterest, other.outgoingInterest) == 0
                && accountsToTransactions.equals(other.accountsToTransactions);
    }

    @Override
    public void createAccount(String account) throws AccountAlreadyExistsException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("das Konto schon existiert");
        }
        accountsToTransactions.put(account, new ArrayList<>());
    }

    @Override
    public void createAccount(String account, List<Transaction> transactions) throws AccountAlreadyExistsException, TransactionAlreadyExistException, TransactionAttributeException {
        if (accountsToTransactions.containsKey(account)) {
            throw new AccountAlreadyExistsException("das Konto schon existiert ");
        }
        List<Transaction> newTransactions = new ArrayList<>();

        for (Transaction transaction : transactions) {
            if (newTransactions.contains(transaction)) {
                throw new TransactionAlreadyExistException("Transaction schon existiert");
            }

            newTransactions.add(transaction);
        }
        for (Transaction transaction : transactions) {

            if (transaction instanceof Payment) {
                Payment payment = (Payment) transaction;

                if (payment.getIncomingInterest() < 0 || payment.getIncomingInterest() > 1 ||
                        payment.getOutgoingInterest() < 0 || payment.getOutgoingInterest() > 1) {

                    throw new TransactionAttributeException("payment interest nich gültig");
                }
            }

            if (transaction instanceof Transfer) {
                if (transaction.getAmount() <= 0) {
                    throw new TransactionAttributeException(" transfer amount nicht gültig");
                }
            }
        }
        accountsToTransactions.put(account, newTransactions);
    }

    @Override
    public void addTransaction(String account, Transaction transaction) throws TransactionAlreadyExistException, AccountDoesNotExistException, TransactionAttributeException {
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("das konto existiert nicht");
        }
        if (accountsToTransactions.get(account).contains(transaction)) {
            throw new TransactionAlreadyExistException("Transaction schon existiert");
        }
        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;

            if (payment.getIncomingInterest() < 0 || payment.getIncomingInterest() > 1 ||
                    payment.getOutgoingInterest() < 0 || payment.getOutgoingInterest() > 1) {

                throw new TransactionAttributeException("Invalid payment interest!");
            }
        }

        if (transaction instanceof Transfer) {
            if (transaction.getAmount() <= 0) {
                throw new TransactionAttributeException("Invalid transfer amount!");
            }
        }
        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;

            payment.setIncomingInterest(incomingInterest);
            payment.setOutgoingInterest(outgoingInterest);
        }
        accountsToTransactions.get(account).add(transaction);
    }

    @Override
    public void removeTransaction(String account, Transaction transaction) throws AccountDoesNotExistException, TransactionDoesNotExistException {
        if (!accountsToTransactions.containsKey(account)) {
            throw new AccountDoesNotExistException("Account does not exist!");
        }

        if (!accountsToTransactions.get(account).contains(transaction)) {
            throw new TransactionDoesNotExistException("Transaction does not exist!");
        }
        accountsToTransactions.get(account).remove(transaction);
    }

    @Override
    public boolean containsTransaction(String account, Transaction transaction) {
        if (!accountsToTransactions.containsKey(account)) {
            return false;
        }
        return accountsToTransactions.get(account).contains(transaction);
    }

    @Override
    public double getAccountBalance(String account) {
        double balance = 0.0;

        for (Transaction transaction : accountsToTransactions.get(account)) {

            if (transaction instanceof Transfer) {
                Transfer transfer = (Transfer) transaction;

                if (transfer.getSender().equals(account)) {
                    balance -= transfer.getAmount();
                } else if (transfer.getRecipient().equals(account)) {
                    balance += transfer.getAmount();
                }

            } else {
                balance += transaction.calculate();
            }
        }

        return balance;
    }

    @Override
    public List<Transaction> getTransactions(String account) {
        return new ArrayList<>(accountsToTransactions.get(account));
    }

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
}
