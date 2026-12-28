package loan;

import java.util.ArrayList;
import java.util.List;

/** The person who asks for the loan. */
public class Borrower {
    private String name;
    private int annualIncome;
    private String country = "DE";
    private List<Debt> debts = new ArrayList<>();

    /** Empty, so that a REST request (JSON) can be turned into a borrower. */
    public Borrower() { }

    public Borrower(String name, int annualIncome) {
        this.name = name;
        this.annualIncome = annualIncome;
    }

    public Borrower(String name, int annualIncome, String country) {
        this(name, annualIncome);
        this.country = country;
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public int getAnnualIncome() { return annualIncome; }

    public void setAnnualIncome(int annualIncome) { this.annualIncome = annualIncome; }

    public String getCountry() { return country; }

    public void setCountry(String country) { this.country = country; }

    public List<Debt> getDebts() { return debts; }

    /** Adds one past debt, and returns the borrower, so calls can be chained. */
    public Borrower debt(int amount, boolean paid) {
        debts.add(new Debt(amount, paid));
        return this;
    }

    public void setDebts(List<Debt> debts) { this.debts = debts; }
}
