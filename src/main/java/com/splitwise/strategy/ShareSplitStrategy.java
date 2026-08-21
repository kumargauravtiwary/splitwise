package com.splitwise.strategy;

import com.splitwise.exception.InvalidSplitException;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Money;
import com.splitwise.model.Split;

import java.util.ArrayList;
import java.util.List;

/** Ratio split, e.g. shares 1:2:1 of 400 → 100, 200, 100. */
public final class ShareSplitStrategy implements SplitStrategy {

    @Override
    public List<Split> calculateSplits(ExpenseRequest request) {
        List<String> participants = request.getParticipantIds();
        List<Integer> shares = request.getShares();
        if (participants.size() != shares.size()) {
            throw new InvalidSplitException("Share split needs one share per participant");
        }
        long totalShares = 0;
        for (Integer share : shares) {
            if (share == null || share <= 0) {
                throw new InvalidSplitException("Shares must be positive integers");
            }
            totalShares += share;
        }
        long totalCents = request.getAmount().cents();
        List<Split> splits = new ArrayList<>(participants.size());
        long allocated = 0;
        for (int i = 0; i < participants.size(); i++) {
            long shareCents;
            if (i == participants.size() - 1) {
                shareCents = totalCents - allocated;
            } else {
                shareCents = (totalCents * shares.get(i)) / totalShares;
                allocated += shareCents;
            }
            splits.add(new Split(participants.get(i), Money.fromCents(shareCents)));
        }
        return splits;
    }
}
