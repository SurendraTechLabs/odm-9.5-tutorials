package loan;

/** One past debt of a borrower. */
public class Debt {
    private int amount;
    private boolean settled;

    /** Empty, so that a JSON request can be turned into a debt. */
    public Debt() { }

    public Debt(int amount, boolean settled) {
        this.amount = amount;
        this.settled = settled;
    }

    public int getAmount() { return amount; }

    public void setAmount(int amount) { this.amount = amount; }

    public boolean isSettled() { return settled; }

    public void setSettled(boolean settled) { this.settled = settled; }
}
