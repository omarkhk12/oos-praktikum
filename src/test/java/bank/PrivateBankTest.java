package bank;

import bank.exceptions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PrivateBankTest {

    PrivateBank bank;
    Payment einzahlung;
    Payment auszahlung;
    IncomingTransfer incoming;
    OutgoingTransfer outgoing;

    @BeforeEach
    public void init() throws Exception {
        // bank mit eigenem ordner nur für die tests
        bank = new PrivateBank("TestBank", 0.05, 0.1, "testdata");

        einzahlung = new Payment("01.01.2026", 1000, "einzahlung", 0.05, 0.1);
        auszahlung = new Payment("02.01.2026", -200, "auszahlung", 0.05, 0.1);
        incoming = new IncomingTransfer("03.01.2026", 500, "gehalt", "unternehmen", "ahmed");
        outgoing = new OutgoingTransfer("04.01.2026", 300, "Miete", "ahmed", "vermiete");

        // konto ahmed mit 3 transaktionen
        bank.createAccount("ahmed");
        bank.addTransaction("ahmed", einzahlung);
        bank.addTransaction("ahmed", incoming);
        bank.addTransaction("ahmed", outgoing);
    }

    @AfterEach
    public void aufraeumen() {
        // alle json dateien und den ordner löschen
        File ordner = new File("testdata");
        File[] dateien = ordner.listFiles();
        if (dateien != null) {
            for (File datei : dateien) {
                datei.delete();
            }
        }
        ordner.delete();
    }

    // Teste Konstruktor
    @Test
    public void konstruktorTest() {
        assertEquals("TestBank", bank.getName());
        assertEquals(0.05, bank.getIncomingInterest());
        assertEquals(0.1, bank.getOutgoingInterest());
        assertEquals("testdata", bank.getDirectoryName());
    }

    // neue bank mit gleichem ordner muss die konten aus den dateien lesen
    @Test
    public void konstruktorLiestDateienTest() throws IOException {
        PrivateBank bank2 = new PrivateBank("TestBank", 0.05, 0.1, "testdata");
        assertEquals(bank, bank2);
        assertTrue(bank2.containsTransaction("ahmed", einzahlung));
    }

    // Teste createAccount
    @Test
    public void createAccountTest() {
        assertDoesNotThrow(() -> bank.createAccount("Omar"));
        assertTrue(new File("testdata/Omar.json").exists());

        // konto gibt es schon
        assertThrows(AccountAlreadyExistsException.class, () -> bank.createAccount("ahmed"));
    }

    // mehrere neue konten
    @ParameterizedTest
    @ValueSource(strings = {"Omar", "Khalil", "Ali"})
    public void createAccountParameterTest(String konto) {
        assertDoesNotThrow(() -> bank.createAccount(konto));
        assertTrue(bank.getTransactions(konto).isEmpty());
    }

    // Teste createAccount mit liste
    @Test
    public void createAccountMitListeTest() {
        List<Transaction> liste = new ArrayList<>();
        liste.add(auszahlung);
        liste.add(incoming);

        assertDoesNotThrow(() -> bank.createAccount("Omar", liste));
        assertEquals(liste, bank.getTransactions("Omar"));

        // konto gibt es schon
        assertThrows(AccountAlreadyExistsException.class, () -> bank.createAccount("ahmed", liste));

        // gleiche transaktion zweimal in der liste
        List<Transaction> doppelt = new ArrayList<>();
        doppelt.add(auszahlung);
        doppelt.add(auszahlung);
        assertThrows(TransactionAlreadyExistException.class, () -> bank.createAccount("Khalil", doppelt));

        // transfer mit negativem betrag ist nicht gültig
        List<Transaction> falsch = new ArrayList<>();
        falsch.add(new Transfer("05.01.2026", -100, "falsch", "ahmed", "Omar"));
        assertThrows(TransactionAttributeException.class, () -> bank.createAccount("Khalil", falsch));
    }

    // Teste addTransaction
    @Test
    public void addTransactionTest() {
        assertDoesNotThrow(() -> bank.addTransaction("ahmed", auszahlung));
        assertTrue(bank.containsTransaction("ahmed", auszahlung));

        // transaktion gibt es schon
        assertThrows(TransactionAlreadyExistException.class, () -> bank.addTransaction("ahmed", einzahlung));

        // konto gibt es nicht
        assertThrows(AccountDoesNotExistException.class, () -> bank.addTransaction("Khalil", auszahlung));

        // transfer mit negativem betrag
        Transfer falsch = new Transfer("05.01.2026", -100, "falsch", "ahmed", "Omar");
        assertThrows(TransactionAttributeException.class, () -> bank.addTransaction("ahmed", falsch));
    }

    // Teste removeTransaction
    @Test
    public void removeTransactionTest() {
        assertDoesNotThrow(() -> bank.removeTransaction("ahmed", einzahlung));
        assertFalse(bank.containsTransaction("ahmed", einzahlung));

        // schon gelöscht
        assertThrows(TransactionDoesNotExistException.class, () -> bank.removeTransaction("ahmed", einzahlung));

        // konto gibt es nicht
        assertThrows(AccountDoesNotExistException.class, () -> bank.removeTransaction("Khalil", einzahlung));
    }

    // Teste containsTransaction
    @Test
    public void containsTransactionTest() {
        assertTrue(bank.containsTransaction("ahmed", einzahlung));
        assertFalse(bank.containsTransaction("ahmed", auszahlung));
        assertFalse(bank.containsTransaction("Khalil", einzahlung));
    }

    // Teste getAccountBalance
    @Test
    public void getAccountBalanceTest() {
        // 950 (1000 - 5%) + 500 - 300 = 1150
        assertEquals(1150, bank.getAccountBalance("ahmed"));
    }

    // Teste getTransactions
    @Test
    public void getTransactionsTest() {
        List<Transaction> erwartet = new ArrayList<>();
        erwartet.add(einzahlung);
        erwartet.add(incoming);
        erwartet.add(outgoing);

        assertEquals(erwartet, bank.getTransactions("ahmed"));
    }

    // Teste getTransactionsSorted
    @Test
    public void getTransactionsSortedTest() {
        List<Transaction> aufsteigend = new ArrayList<>();
        aufsteigend.add(outgoing);    // -300
        aufsteigend.add(incoming);    // 500
        aufsteigend.add(einzahlung);  // 950
        assertEquals(aufsteigend, bank.getTransactionsSorted("ahmed", true));

        List<Transaction> absteigend = new ArrayList<>();
        absteigend.add(einzahlung);
        absteigend.add(incoming);
        absteigend.add(outgoing);
        assertEquals(absteigend, bank.getTransactionsSorted("ahmed", false));
    }

    // Teste getTransactionsByType
    @Test
    public void getTransactionsByTypeTest() {
        List<Transaction> positiv = new ArrayList<>();
        positiv.add(einzahlung);
        positiv.add(incoming);
        assertEquals(positiv, bank.getTransactionsByType("ahmed", true));

        List<Transaction> negativ = new ArrayList<>();
        negativ.add(outgoing);
        assertEquals(negativ, bank.getTransactionsByType("ahmed", false));
    }

    // Teste equals
    @Test
    public void equalsTest() throws IOException {
        // kopie liest die gleichen dateien -> gleich
        PrivateBank kopie = new PrivateBank(bank);
        assertTrue(bank.equals(kopie));

        // andere bank -> nicht gleich
        PrivateBank andereBank = new PrivateBank("AndereBank", 0.05, 0.1, "testdata");
        assertFalse(bank.equals(andereBank));
    }

    // Teste toString
    @Test
    public void toStringTest() {
        String erwartet = "private Bank {name : TestBank / , Incoming Interest: 0.05, Outgoing Interest: 0.1, "
                + "accountsToTransactions: {ahmed=[" + einzahlung + ", " + incoming + ", " + outgoing + "]}}";
        assertEquals(erwartet, bank.toString());
    }
}