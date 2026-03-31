package mypackage;
import java.util.ArrayList;
import java.util.List;

public class ExpenseManager {
    private double paycheck;
    private String paycheckDate, currentDate, currentMonth;
    private List<Expense> expenses = new ArrayList<>();
    private static final int MAX_CATEGORIES = 10;

    public ExpenseManager() {}

    public void setPaycheck(double paycheck) { this.paycheck = paycheck; }
    public void setPaycheckDate(String date) { this.paycheckDate = date; }
    public void setCurrentDate(String date) { this.currentDate = date; }
    public void setCurrentMonth(String month) { this.currentMonth = month; }

    public boolean addExpense(String category, double amount) {
        if (expenses.size() >= MAX_CATEGORIES) return false;

        // Check if category exists
        for (Expense exp : expenses) {
            if (exp.getCategory().equalsIgnoreCase(category)) {
                exp.setAmount(exp.getAmount() + amount);
                return true;
            }
        }

        expenses.add(new Expense(category, amount));
        return true;
    }

    public boolean deleteExpense(String category) {
        return expenses.removeIf(exp -> exp.getCategory().equalsIgnoreCase(category));
    }

    public boolean editExpense(String category, double newAmount) {
        for (Expense exp : expenses) {
            if (exp.getCategory().equalsIgnoreCase(category)) {
                exp.setAmount(newAmount);
                return true;
            }
        }
        return false;
    }

    public double getTotalExpenses() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }

    public double getBalance() {
        return paycheck - getTotalExpenses();
    }

    public List<Expense> getExpenses() { return new ArrayList<>(expenses); }
    public double getPaycheck() { return paycheck; }
    public String getCurrentMonth() { return currentMonth; }
}