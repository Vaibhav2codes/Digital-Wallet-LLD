import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Wallet {

    private final String name;
    private BigDecimal totalBalance;
    private BigDecimal reservedFD = BigDecimal.ZERO;
    private final List<Transaction> transactions = new ArrayList<>();
    private final int creationIndex;

    private boolean fdActive = false;
    private BigDecimal fdAmount = BigDecimal.ZERO;
    private int fdRemainingTx = 0;

    private int txnCount = 0;

    public Wallet(String name, BigDecimal initialamount, int creationIndex) {
        this.name = name;
        this.totalBalance = initialamount;
        this.creationIndex = creationIndex;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public BigDecimal getAvailableBalance() {
        return totalBalance.subtract(reservedFD);
    }

    public int getCreationIndex() {
        return creationIndex;
    }

    public int getTransactionCount() {
        return txnCount;
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public void addTransaction(long id, TransactionType type, BigDecimal amount, String desc) {
        transactions.add(new Transaction(id, type, amount, desc));
        txnCount++;
    }

    public void debit(BigDecimal amt) {
        totalBalance = totalBalance.subtract(amt);
    }

    public void credit(BigDecimal amt) {
        totalBalance = totalBalance.add(amt);
    }

    public boolean hasActiveFD() {
        return fdActive;
    }

    public BigDecimal getFdAmount() {
        return fdAmount;
    }

    public int getFdRemainingTxs() {
        return fdRemainingTx;
    }

    public void startFixedDeposit(BigDecimal amt, int requiredTxs) {
        reservedFD = amt;
        fdAmount = amt;
        fdActive = true;
        fdRemainingTx = requiredTxs;
    }

    public void onParticipatedInTransaction() {
        if (!fdActive) return;
        fdRemainingTx--;
        if (fdRemainingTx <= 0) completeFD();
    }

    private void completeFD() {
        reservedFD = BigDecimal.ZERO;
        fdActive = false;
        fdAmount = BigDecimal.ZERO;
        fdRemainingTx = 0;
        totalBalance.add(BigDecimal.valueOf(10L));
    }
}
