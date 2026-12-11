package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {

    Transfer transfer1;

    @BeforeEach
    public void init() {
        // test objekt für alle tests
        transfer1 = new Transfer("01.01.2026", 200, "Miete", "ahmed", "Omar");
    }

    // Teste Konstruktor
    @Test
    public void konstruktorTest() {
        assertEquals("01.01.2026", transfer1.getDate());
        assertEquals(200, transfer1.getAmount());
        assertEquals("Miete", transfer1.getDescription());
        assertEquals("ahmed", transfer1.getSender());
        assertEquals("Omar", transfer1.getRecipient());
    }

    // Teste Kopie Konstruktor
    @Test
    public void kopieKonstruktorTest() {
        Transfer kopie = new Transfer(transfer1);

        assertEquals(transfer1.getDate(), kopie.getDate());
        assertEquals(transfer1.getAmount(), kopie.getAmount());
        assertEquals(transfer1.getDescription(), kopie.getDescription());
        assertEquals(transfer1.getSender(), kopie.getSender());
        assertEquals(transfer1.getRecipient(), kopie.getRecipient());
    }

    // normaler transfer -> amount bleibt gleich
    @Test
    public void calculateTest() {
        assertEquals(200, transfer1.calculate());
    }

    // incoming transfer muss positiv sein
    @ParameterizedTest
    @ValueSource(doubles = {50, 200, 1000})
    public void calculateIncomingTest(double betrag) {
        IncomingTransfer incoming = new IncomingTransfer("01.01.2026", betrag, "gehalt", "unternehmen", "ahmed");
        assertEquals(betrag, incoming.calculate());
    }

    // outgoing transfer muss negativ sein
    @ParameterizedTest
    @ValueSource(doubles = {50, 200, 1000})
    public void calculateOutgoingTest(double betrag) {
        OutgoingTransfer outgoing = new OutgoingTransfer("01.01.2026", betrag, "Miete", "ahmed", "vermiete");
        assertEquals(-betrag, outgoing.calculate());
    }

    // Teste equals
    @Test
    public void equalsTest() {
        Transfer kopie = new Transfer(transfer1);
        assertTrue(transfer1.equals(kopie));

        // empfänger ändern nicht mehr gleich
        kopie.setRecipient("Khalil");
        assertFalse(transfer1.equals(kopie));
    }

    // Teste toString
    @Test
    public void toStringTest() {
        String erwartet = "Date: 01.01.2026, Amount: 200.0, Description: Miete, Sender: ahmed, Recipient: Omar, Calculated Amount: 200.0";
        assertEquals(erwartet, transfer1.toString());
    }
}