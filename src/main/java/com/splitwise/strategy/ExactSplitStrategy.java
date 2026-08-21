package com.splitwise.strategy;

import com.splitwise.exception.InvalidSplitException;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Money;
import com.splitwise.model.Split;

import java.util.ArrayList;
import java.util.List;

public final class ExactSplitStrategy implements SplitStrategy {

    @Override
    public List<Split> calculateSplits(ExpenseRequest request) {
        List<String> participants = request.getParticipantIds();
        List<Money> amounts = request.getExactAmounts();
        if (participants.size() != amounts.size()) {
            throw new InvalidSplitException("Exact split needs one amount per participant");
        }
        Money sum = Money.ZERO;
        List<Split> splits = new ArrayList<>(participants.size());
        for (int i = 0; i < participants.size(); i++) {
            Money share = amounts.get(i);
            sum = sum.add(share);
            splits.add(new Split(participants.get(i), share));
        }
        if (!sum.equals(request.getAmount())) {
            throw new InvalidSplitException(
                    "Exact amounts " + sum + " must equal expense total " + request.getAmount());
        }
        return splits;
    }
}
