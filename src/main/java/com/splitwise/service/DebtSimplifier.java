package com.splitwise.service;

import com.splitwise.model.Balance;
import com.splitwise.model.Money;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Greedy min-cash-flow: repeatedly match the largest debtor with the largest
 * creditor. Optimal transaction count is NP-hard; this is the interview-standard
 * approximation used by Splitwise-style simplify.
 */
public final class DebtSimplifier {

    public List<Balance> simplify(List<Balance> pairwiseBalances) {
        record Node(String userId, Money net) {
        }

        java.util.Map<String, Money> nets = new java.util.HashMap<>();
        for (Balance balance : pairwiseBalances) {
            nets.merge(balance.getFromUserId(), balance.getAmount().negate(), Money::add);
            nets.merge(balance.getToUserId(), balance.getAmount(), Money::add);
        }

        PriorityQueue<Node> debtors = new PriorityQueue<>(Comparator.comparing(Node::net));
        PriorityQueue<Node> creditors = new PriorityQueue<>((a, b) -> b.net().compareTo(a.net()));
        for (var entry : nets.entrySet()) {
            if (entry.getValue().isNegative()) {
                debtors.add(new Node(entry.getKey(), entry.getValue()));
            } else if (entry.getValue().isPositive()) {
                creditors.add(new Node(entry.getKey(), entry.getValue()));
            }
        }

        List<Balance> simplified = new ArrayList<>();
        while (!debtors.isEmpty() && !creditors.isEmpty()) {
            Node debtor = debtors.poll();
            Node creditor = creditors.poll();
            Money settleAmount = debtor.net().abs().min(creditor.net());
            simplified.add(new Balance(debtor.userId(), creditor.userId(), settleAmount));

            Money debtorLeft = debtor.net().add(settleAmount);
            Money creditorLeft = creditor.net().subtract(settleAmount);
            if (debtorLeft.isNegative()) {
                debtors.add(new Node(debtor.userId(), debtorLeft));
            }
            if (creditorLeft.isPositive()) {
                creditors.add(new Node(creditor.userId(), creditorLeft));
            }
        }
        return simplified;
    }
}
