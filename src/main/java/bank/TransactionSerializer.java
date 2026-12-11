package bank;

import com.google.gson.*;

import java.lang.reflect.Type;
/**
 * Serialisiert und deserialisiert Transaktionen mit Gson.
 * Speichert CLASSNAME und INSTANCE wie in PersistenceSample.json.
 *
 * @author Omar Khalil
 */

public class TransactionSerializer implements JsonSerializer<Transaction>, JsonDeserializer<Transaction> {
    /**
     * Wandelt eine Transaktion in JSON um.
     *
     * @param transaction die Transaktion
     * @param type Typ der Transaktion
     * @param context Gson Kontext
     * @return JSON-Objekt mit CLASSNAME und INSTANCE
     */
    @Override
    public JsonElement serialize(Transaction transaction, Type type, JsonSerializationContext context) {
        JsonObject result = new JsonObject();
        JsonObject instance = new JsonObject();

        if (transaction instanceof Payment) {
            Payment payment = (Payment) transaction;
            result.addProperty("CLASSNAME", "Payment");
            instance.addProperty("incomingInterest", payment.getIncomingInterest());
            instance.addProperty("outgoingInterest", payment.getOutgoingInterest());
        } else if (transaction instanceof IncomingTransfer) {
            IncomingTransfer transfer = (IncomingTransfer) transaction;
            result.addProperty("CLASSNAME", "IncomingTransfer");
            instance.addProperty("sender", transfer.getSender());
            instance.addProperty("recipient", transfer.getRecipient());
        } else if (transaction instanceof OutgoingTransfer) {
            OutgoingTransfer transfer = (OutgoingTransfer) transaction;
            result.addProperty("CLASSNAME", "OutgoingTransfer");
            instance.addProperty("sender", transfer.getSender());
            instance.addProperty("recipient", transfer.getRecipient());
        }

        instance.addProperty("date", transaction.getDate());
        instance.addProperty("amount", transaction.getAmount());
        instance.addProperty("description", transaction.getDescription());

        result.add("INSTANCE", instance);
        return result;
    }
    /**
     * Wandelt JSON wieder in eine Transaktion um.
     *
     * @param json das JSON-Element
     * @param type Typ der Transaktion
     * @param context Gson Kontext
     * @return Payment, IncomingTransfer oder OutgoingTransfer
     * @throws JsonParseException wenn der CLASSNAME unbekannt ist
     */
    @Override
    public Transaction deserialize(JsonElement json, Type type, JsonDeserializationContext context)
            throws JsonParseException {
        JsonObject object = json.getAsJsonObject();
        String className = object.get("CLASSNAME").getAsString();
        JsonObject instance = object.get("INSTANCE").getAsJsonObject();

        String date = instance.get("date").getAsString();
        double amount = instance.get("amount").getAsDouble();
        String description = instance.get("description").getAsString();

        if (className.equals("Payment")) {
            double incomingInterest = instance.get("incomingInterest").getAsDouble();
            double outgoingInterest = instance.get("outgoingInterest").getAsDouble();
            return new Payment(date, amount, description, incomingInterest, outgoingInterest);
        } else if (className.equals("IncomingTransfer")) {
            String sender = instance.get("sender").getAsString();
            String recipient = instance.get("recipient").getAsString();
            return new IncomingTransfer(date, amount, description, sender, recipient);
        } else if (className.equals("OutgoingTransfer")) {
            String sender = instance.get("sender").getAsString();
            String recipient = instance.get("recipient").getAsString();
            return new OutgoingTransfer(date, amount, description, sender, recipient);
        }

        throw new JsonParseException("Unknown CLASSNAME: " + className);
    }
}