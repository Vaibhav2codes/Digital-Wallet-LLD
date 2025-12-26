import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class DigitalWallet {

    public static final int MONEY_SCALE = 4;
    public static final BigDecimal MIN_TRANSFER =
            new BigDecimal("0.0001").setScale(MONEY_SCALE, RoundingMode.DOWN);

    public static final BigDecimal OFFER1_REWARD = new BigDecimal("10");
    public static final BigDecimal OFFER2_REWARD_1 = new BigDecimal("10");
    public static final BigDecimal OFFER2_REWARD_2 = new BigDecimal("5");
    public static final BigDecimal OFFER2_REWARD_3 = new BigDecimal("2");
    public static final int FD_REQUIRED_TX = 5;

    private final Map<String, Wallet> wallets = new HashMap<>();
    private final List<String> creationOrder = new ArrayList<>();//how my list is getting created in which order
    private long txnCounter = 0;

    public void processCommand(String line) {
        if (line == null || line.isBlank()) return;

        String[] parts = line.trim().split("\\s+");
        String cmd = parts[0];

        try {
            switch (cmd) {
                case "CreateWallet" -> createWallet(parts[1], parse(parts[2]));
                case "TransferMoney" -> transfer(parts[1], parts[2], parse(parts[3]));
                case "Statement" -> statement(parts[1]);
                case "Overview" -> overview();
                case "Offer2" -> offer2();
                case "FixedDeposit" -> fixedDeposit(parts[1], parse(parts[2]));
                case "Exit" -> System.exit(0);
                default -> System.out.println("Unknown command: " + cmd);
            }
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private BigDecimal parse(String s) {
        return new BigDecimal(s).setScale(MONEY_SCALE, RoundingMode.DOWN);
    }

    private long nextId() { return ++txnCounter; }

    private void createWallet(String name, BigDecimal initial) throws WalletException {
        if (wallets.containsKey(name)) throw new WalletException("Wallet exists");
        wallets.put(name, new Wallet(name, initial, creationOrder.size()));
        creationOrder.add(name);
    }

    private void transfer(String from, String to, BigDecimal amount) throws WalletException {
        Wallet w1 = wallets.get(from);
        Wallet w2 = wallets.get(to);

        if (w1 == null) throw new WalletException("Sender missing");
        if (w2 == null) throw new WalletException("Receiver missing");

        if (w1.getAvailableBalance().compareTo(amount) < 0)
            throw new WalletException("Insufficient funds");

        w1.addTransaction(nextId(), TransactionType.DEBIT, amount, "to " + to);
        w1.debit(amount);

        w2.addTransaction(nextId(), TransactionType.CREDIT, amount, "from " + from);
        w2.credit(amount);

        if (w1.getTotalBalance().compareTo(w2.getTotalBalance()) == 0) {
            w1.credit(OFFER1_REWARD);
            w1.addTransaction(nextId(), TransactionType.CREDIT, OFFER1_REWARD, "Offer1 reward");
            w2.credit(OFFER1_REWARD);
            w2.addTransaction(nextId(), TransactionType.CREDIT, OFFER1_REWARD, "Offer1 reward");
            System.out.println("Offer1 applied: both " + from + " and " + to + " credited F₹ " + OFFER1_REWARD);
        }

        w1.onParticipatedInTransaction();
        w2.onParticipatedInTransaction();
    }

    private void statement(String name) throws WalletException {
        Wallet w = wallets.get(name);
        if (w == null) throw new WalletException("Wallet missing");

        System.out.println("Statement " + name);
        for (Transaction t : w.getTransactions()) {
            System.out.println(t.brief());
        }
    }

    private void overview() {
        creationOrder.forEach(name -> {
            Wallet w = wallets.get(name);
            String out = name + " " + w.getTotalBalance();

            if (w.hasActiveFD())
                out += " FD=" + w.getFdAmount() + " remTx=" + w.getFdRemainingTxs();

            System.out.println(out);
        });
    }

    private void offer2() {
        List<Wallet> sorted = new ArrayList<>(wallets.values());
        sorted.sort((a, b) -> {
            int c = Integer.compare(b.getTransactionCount(), a.getTransactionCount());
            if (c != 0) return c;
            c = b.getTotalBalance().compareTo(a.getTotalBalance());
            return (c != 0 ? c : Integer.compare(a.getCreationIndex(), b.getCreationIndex()));
        });

        BigDecimal[] rewards = {OFFER2_REWARD_1, OFFER2_REWARD_2, OFFER2_REWARD_3};

        for (int i = 0; i < Math.min(3, sorted.size()); i++) {
            Wallet w = sorted.get(i);
            w.credit(rewards[i]);
            w.addTransaction(nextId(), TransactionType.CREDIT, rewards[i], "Offer2 rank " + (i + 1));
        }
    }

    private void fixedDeposit(String name, BigDecimal amount) throws WalletException {
        Wallet w = wallets.get(name);
        if (w == null) throw new WalletException("Wallet missing");
        if (w.getAvailableBalance().compareTo(amount) < 0)
            throw new WalletException("Not enough balance");

        w.startFixedDeposit(amount, FD_REQUIRED_TX);
    }
}
