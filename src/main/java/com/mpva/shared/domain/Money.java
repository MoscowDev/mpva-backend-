package com.mpva.shared.domain;

import com.mpva.shared.exception.BusinessRuleViolationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public final class Money extends ValueObject {

    private final BigDecimal amount;
    private final Currency currency;

    public static final Currency NGN = Currency.getInstance("NGN");

    private Money(BigDecimal amount, Currency currency) {
        if (amount == null) throw new BusinessRuleViolationException("Amount cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) < 0) throw new BusinessRuleViolationException("Amount cannot be negative");
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency;
    }

    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }

    public static Money ofNgn(BigDecimal amount) {
        return new Money(amount, NGN);
    }

    public static Money ofNgn(long amount) {
        return ofNgn(BigDecimal.valueOf(amount));
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO, NGN);
    }

    public Money add(Money other) {
        assertSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        assertSameCurrency(other);
        BigDecimal result = this.amount.subtract(other.amount);
        if (result.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleViolationException("Subtraction would result in negative money");
        }
        return new Money(result, this.currency);
    }

    public Money multiply(BigDecimal factor) {
        return new Money(this.amount.multiply(factor), this.currency);
    }

    public Money percentage(int percent) {
        return multiply(BigDecimal.valueOf(percent).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
    }

    public boolean isGreaterThan(Money other) {
        assertSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }

    public boolean isLessThan(Money other) {
        assertSameCurrency(other);
        return this.amount.compareTo(other.amount) < 0;
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    private void assertSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new BusinessRuleViolationException("Cannot operate on different currencies: " + this.currency + " vs " + other.currency);
        }
    }

    @Override
    protected Object[] getEqualityComponents() {
        return new Object[]{amount, currency};
    }

    @Override
    public String toString() {
        return currency.getSymbol() + " " + amount.toPlainString();
    }
}
