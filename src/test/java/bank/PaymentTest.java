package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class PaymentTest {

    private Payment incomingPayment;
    private Payment outgoingPayment;

    @BeforeEach
    public void init() {
        incomingPayment = new Payment("01.01.2026", 1000, "Einzahlung", 0.05, 0.1);
        outgoingPayment = new Payment("02.01.2026", -500, "Auszahlung", 0.05, 0.1);
    }

    @Test
    public void testConstructor() {
        assertEquals("01.01.2026", incomingPayment.getDate());
        assertEquals(1000, incomingPayment.getAmount());
        assertEquals("Einzahlung", incomingPayment.getDescription());
        assertEquals(0.05, incomingPayment.getIncomingInterest());
        assertEquals(0.1, incomingPayment.getOutgoingInterest());
    }

    @Test
    public void testCopyConstructor() {
        Payment copy = new Payment(incomingPayment);
        assertEquals(incomingPayment.getDate(), copy.getDate());
        assertEquals(incomingPayment.getAmount(), copy.getAmount());
        assertEquals(incomingPayment.getDescription(), copy.getDescription());
        assertEquals(incomingPayment.getIncomingInterest(), copy.getIncomingInterest());
        assertEquals(incomingPayment.getOutgoingInterest(), copy.getOutgoingInterest());
    }

    @Test
    public void testCalculateIncomingInterest() {
        // 1000 - 1000 * 0.05 = 950
        assertEquals(950, incomingPayment.calculate());
    }

    @Test
    public void testCalculateOutgoingInterest() {
        // -500 + (-500 * 0.1) = -550
        assertEquals(-550, outgoingPayment.calculate());
    }

    @ParameterizedTest
    @ValueSource(doubles = {100, 250, 1000})
    public void testCalculateIncomingInterestParameterized(double amount) {
        incomingPayment.setAmount(amount);
        assertEquals(amount - amount * 0.05, incomingPayment.calculate());
    }

    @ParameterizedTest
    @ValueSource(doubles = {-100, -250, -1000})
    public void testCalculateOutgoingInterestParameterized(double amount) {
        outgoingPayment.setAmount(amount);
        assertEquals(amount + amount * 0.1, outgoingPayment.calculate());
    }

    @Test
    public void testEquals() {
        Payment copy = new Payment(incomingPayment);
        assertEquals(incomingPayment, copy);
        assertNotEquals(incomingPayment, outgoingPayment);
    }

    @Test
    public void testToString() {
        String expected = "Date: 01.01.2026, Amount: 950.0, Description: Einzahlung, "
                + "Incoming Interest: 0.05, Outgoing Interest: 0.1, Calculated Amount: 950.0";
        assertEquals(expected, incomingPayment.toString());
    }
    // ungültiger zinssatz wird nicht übernommen
    @ParameterizedTest
    @ValueSource(doubles = {-0.5, 1.5})
    public void falscherZinssatzTest(double zins) {
        incomingPayment.setIncomingInterest(zins);
        incomingPayment.setOutgoingInterest(zins);
        assertEquals(0.05, incomingPayment.getIncomingInterest());
        assertEquals(0.1, incomingPayment.getOutgoingInterest());
    }

    // betrag 0  calculate gibt 0 zurück
    @Test
    public void calculateNullTest() {
        incomingPayment.setAmount(0);
        assertEquals(0, incomingPayment.calculate());
    }
}