package com.splitwise.service;

import com.splitwise.model.Balance;
import com.splitwise.model.Money;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pairwise net ledger. {@code sheet[A][B] > 0} means A owes B that amount.
 * The reverse entry is always the negation so lookups stay O(1).
 */
public final class BalanceSheet {

    private final Map<String, Map<String, Money>> sheet = new HashMap<>();

    public void addDebt(String fromUserId, String toUserId, Money amount) {
        if (fromUserId.equals(toUserId) || amount.isZero()) {
            return;
        }
        Money updated = getOwed(fromUserId, toUserId).add(amount);
        put(fromUserId, toUserId, updated);
        put(toUserId, fromUserId, updated.negate());
    }

    /** {@code fromUserId} pays {@code toUserId}, reducing what from owes to. */
    public void settle(String fromUserId, String toUserId, Money amount) {
        addDebt(fromUserId, toUserId, amount.negate());
    }

    public Money getOwed(String fromUserId, String toUserId) {
        return sheet.getOrDefault(fromUserId, Map.of()).getOrDefault(toUserId, Money.ZERO);
    }

    public List<Balance> getBalancesForUser(String userId) {
        List<Balance> result = new ArrayList<>();
        Map<String, Money> row = sheet.getOrDefault(userId, Map.of());
        for (Map.Entry<String, Money> entry : row.entrySet()) {
            if (entry.getValue().isPositive()) {
                result.add(new Balance(userId, entry.getKey(), entry.getValue()));
            } else if (entry.getValue().isNegative()) {
                result.add(new Balance(entry.getKey(), userId, entry.getValue().abs()));
            }
        }
        return result;
    }

    /** Unique directed edges: from owes to. Reverse (negative) entries are skipped. */
    public List<Balance> getAllPositiveBalances() {
        List<Balance> result = new ArrayList<>();
        for (Map.Entry<String, Map<String, Money>> from : sheet.entrySet()) {
            for (Map.Entry<String, Money> to : from.getValue().entrySet()) {
                if (to.getValue().isPositive()) {
                    result.add(new Balance(from.getKey(), to.getKey(), to.getValue()));
                }
            }
        }
        return result;
    }

    public Money netBalance(String userId) {
        Money net = Money.ZERO;
        for (Money value : sheet.getOrDefault(userId, Map.of()).values()) {
            net = net.subtract(value);
        }
        return net;
    }

    private void put(String from, String to, Money amount) {
        if (amount.isZero()) {
            Map<String, Money> row = sheet.get(from);
            if (row != null) {
                row.remove(to);
                if (row.isEmpty()) {
                    sheet.remove(from);
                }
            }
            return;
        }
        sheet.computeIfAbsent(from, key -> new HashMap<>()).put(to, amount);
    }
}
