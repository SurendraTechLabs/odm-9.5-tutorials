package loan;

import java.util.ArrayList;
import java.util.List;

/** A loan request. */
public class Loan {
    private int amount;
    private String type = "Personal";
    private boolean approved = true;
    private double rate;
    private int fee;
    private List<String> reasons = new ArrayList<>();
    private Borrower borrower;

    /** Empty, so that a JSON request can be turned into a loan. */
    public Loan() { }

    public Loan(int amount) {
        this(amount, new Borrower("unknown", 0));
    }

    public Loan(int amount, Borrower borrower) {
        this.amount = amount;
        this.borrower = borrower;
    }

    public Loan(int amount, String type, Borrower borrower) {
        this(amount, borrower);
        this.type = type;
    }

    public int getAmount() { return amount; }

    public void setAmount(int amount) { this.amount = amount; }

    public String getType() { return type; }

    public void setType(String type) { this.type = type; }

    public Borrower getBorrower() { return borrower; }

    public void setBorrower(Borrower borrower) { this.borrower = borrower; }

    public boolean isApproved() { return approved; }

    public void setApproved(boolean approved) { this.approved = approved; }

    public double getRate() { return rate; }

    public void setRate(double rate) {
        this.rate = rate;
        System.out.println("Interest rate: " + rate + " %");
    }

    public int getFee() { return fee; }

    public void setFee(int fee) { this.fee = fee; }

    public List<String> getReasons() { return reasons; }

    /** Rejects the loan and remembers why. */
    public void reject(String reason) {
        approved = false;
        reasons.add(reason);
        System.out.println("Rejected: " + reason);
    }
}
