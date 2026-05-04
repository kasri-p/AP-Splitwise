package models.enums;

/*
Explanation:
- We need to define a currency enum.
- currencies in out app are some constants that we need to define them in our code once and use them in our code.
- each currency has some data, put them here and use some methods to work with currencies so simply.
 */

public enum Currency {
    GTC(1),
    SUD(2),  // 1 SUD = 0.5 GTC
    QTR(5); // 1 QTR = 0.2 GTC

    private final int valueInGTC;

    Currency(int valueInGTC) {
        this.valueInGTC = valueInGTC;
    }

    public static boolean isValid(String currency) {
        try {
            valueOf(currency);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static int convert(int amount, Currency from, Currency to) {
        if (from == to) {
            return amount;
        }
        // First convert to GTC
        int amountInGTC;
        if (from == Currency.GTC) {
            amountInGTC = amount;
        } else {
            // Convert from source currency to GTC
            amountInGTC = amount / from.getValueInGTC();
        }
        // Then convert from GTC to target currency
        if (to == Currency.GTC) {
            return amountInGTC;
        } else {
            // Convert from GTC to target currency
            return amountInGTC * to.getValueInGTC();
        }
    }

    public int getValueInGTC() {
        return valueInGTC;
    }

    public String getName() {
        return this.name();
    }

    public int convertToInt(int amount, Currency targetCurrency) {
        return convert(amount, this, targetCurrency);
    }
}