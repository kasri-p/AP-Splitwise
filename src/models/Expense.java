package models;

import models.enums.Currency;

import java.util.HashMap;
import java.util.Map;

/*
Explanation:
- This class represents an expense in our app.
- It tracks who paid, who owes, and how much in a specific currency.
 */

public class Expense {
    private User payer; // The user who paid the expense
    private Map<User, Integer> userExpenses; // Map of users and how much they owe for this expense
    private Currency currency; // The currency of this expense

    public Expense(User payer, Map<User, Integer> userExpenses, Currency currency) {
        this.payer = payer;
        this.userExpenses = userExpenses;
        this.currency = currency;
    }

    public User getPayer() {
        return payer;
    }

    public Map<User, Integer> getUserExpenses() {
        return userExpenses;
    }

    public Currency getCurrency() {
        return currency;
    }

    /**
     * Calculate how much a specific user owes to the payer for this expense.
     * If user is the payer or not in userExpenses, return 0.
     */
    public int getAmountUserOwes(User user) {
        if (user.equals(payer) || !userExpenses.containsKey(user)) {
            return 0;
        }
        return userExpenses.get(user);
    }

    /**
     * Convert an amount from this expense's currency to another currency
     */
    public int convertAmount(int amount, Currency targetCurrency) {
        return Currency.convert(amount, this.currency, targetCurrency);
    }
}