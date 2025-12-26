import java.math.BigDecimal;

public class Transaction {

    private final long id;
    private final TransactionType type;
    private final BigDecimal amount;
    private final String description;

    public Transaction(long id, TransactionType type, BigDecimal amount, String description) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.description = description;
    }

    public String brief() {
        return description + " " + type.toString().toLowerCase() + " " +
                amount.stripTrailingZeros().toPlainString();
    }
}
