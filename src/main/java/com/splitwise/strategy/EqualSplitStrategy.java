package com.splitwise.strategy;

import com.splitwise.exception.InvalidSplitException;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Money;
import com.splitwise.model.Split;

import java.util.ArrayList;
import java.util.List;

/**
 * Divides equally; leftover cents go to the first participants so the total
 * always matches the expense amount (classic 100/3 problem).
 */
public final class EqualSplitStrategy implements SplitStrategy {

    @Override
    public List<Split> calculateSplits(ExpenseRequest request) {
        List<String> participants = request.getParticipantIds();
        int n = participants.size();
        if (n == 0) {
            throw new InvalidSplitException("Equal split needs at least one participant");
        }
        long total = request.getAmount().cents();
        long base = total / n;
        long remainder = total % n;
        List<Split> splits = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            long share = base + (i < remainder ? 1 : 0);
            splits.add(new Split(participants.get(i), Money.fromCents(share)));
        }
        return splits;
    }
}
