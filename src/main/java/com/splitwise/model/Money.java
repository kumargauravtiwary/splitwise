package com.splitwise.model;

import java.util.Objects;

/**
 * Immutable money value stored as integer cents to avoid floating-point drift
 * when splitting remainders (e.g. 100 / 3).
 */
public final class Money implements Comparable<Money> {

    public static final Money ZERO = new Money(0);

    private final long cents;

    private Money(long cents) {
        this.cents = cents;
    }

    public static Money fromCents(long cents) {
        return cents == 0 ? ZERO : new Money(cents);
    }

    /** Parses amounts like "100", "99.5", "12.34". */
    public static Money of(String amount) {
        Objects.requireNonNull(amount, "amount");
        String trimmed = amount.trim();
        boolean negative = trimmed.startsWith("-");
        if (negative) {
            trimmed = trimmed.substring(1);
        }
        String[] parts = trimmed.split("\\.");
        long major = Long.parseLong(parts[0].isEmpty() ? "0" : parts[0]);
        long minor = 0;
        if (parts.length > 2) {
            throw new IllegalArgumentException("Invalid money: " + amount);
        }
        if (parts.length == 2) {
            String fraction = parts[1];
            if (fraction.length() > 2) {
                throw new IllegalArgumentException("Money supports at most 2 decimal places: " + amount);
            }
            if (fraction.length() == 1) {
                fraction = fraction + "0";
            }
            minor = Long.parseLong(fraction);
        }
        long value = major * 100 + minor;
        return fromCents(negative ? -value : value);
    }

    public static Money of(double amount) {
        return fromCents(Math.round(amount * 100.0));
    }

    public long cents() {
        return cents;
    }

    public boolean isZero() {
        return cents == 0;
    }

    public boolean isPositive() {
        return cents > 0;
    }

    public boolean isNegative() {
        return cents < 0;
    }

    public Money add(Money other) {
        return fromCents(this.cents + other.cents);
    }

    public Money subtract(Money other) {
        return fromCents(this.cents - other.cents);
    }

    public Money negate() {
        return fromCents(-this.cents);
    }

    public Money abs() {
        return cents < 0 ? negate() : this;
    }

    public Money min(Money other) {
        return this.cents <= other.cents ? this : other;
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(this.cents, other.cents);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Money money)) {
            return false;
        }
        return cents == money.cents;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(cents);
    }

    @Override
    public String toString() {
        long abs = Math.abs(cents);
        String sign = cents < 0 ? "-" : "";
        return sign + (abs / 100) + "." + String.format("%02d", abs % 100);
    }
}
