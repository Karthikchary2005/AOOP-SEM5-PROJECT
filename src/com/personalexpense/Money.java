package com.personalexpense;

/**
 * Immutable INR money value. Amounts are stored as paise, never as double.
 */
public record Money(long paise) {
    public Money {
        if (paise < 0) {
            throw new IllegalArgumentException("Money cannot be negative.");
        }
    }

    public static Money rupees(long rupees) {
        if (rupees < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        return new Money(Math.multiplyExact(rupees, 100));
    }

    public Money plus(Money other) {
        return new Money(Math.addExact(paise, other.paise));
    }

    public Money minus(Money other) {
        if (other.paise > paise) {
            throw new IllegalArgumentException("Result cannot be negative.");
        }
        return new Money(paise - other.paise);
    }

    public Money minusOrZero(Money other) {
        return new Money(Math.max(0, paise - other.paise));
    }

    public String format() {
        return "₹" + (paise / 100) + "." + String.format("%02d", paise % 100);
    }

    @Override
    public String toString() {
        return format();
    }
}
