package com.splitwise.service;

import com.splitwise.exception.InvalidSplitException;
import com.splitwise.exception.SplitwiseException;
import com.splitwise.factory.SplitStrategyFactory;
import com.splitwise.model.Expense;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Group;
import com.splitwise.model.Money;
import com.splitwise.model.Settlement;
import com.splitwise.model.Split;
import com.splitwise.repository.ExpenseRepository;
import com.splitwise.strategy.SplitStrategy;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ExpenseService {

    private final ExpenseRepository expenses;
    private final UserService userService;
    private final GroupService groupService;
    private final BalanceSheet balanceSheet;
    private final SplitStrategyFactory splitStrategyFactory;

    public ExpenseService(
            ExpenseRepository expenses,
            UserService userService,
            GroupService groupService,
            BalanceSheet balanceSheet,
            SplitStrategyFactory splitStrategyFactory
    ) {
        this.expenses = expenses;
        this.userService = userService;
        this.groupService = groupService;
        this.balanceSheet = balanceSheet;
        this.splitStrategyFactory = splitStrategyFactory;
    }

    public Expense addExpense(ExpenseRequest request) {
        userService.get(request.getPaidByUserId());
        for (String participantId : request.getParticipantIds()) {
            userService.get(participantId);
        }
        validateParticipantsUnique(request.getParticipantIds());
        if (request.getGroupId() != null) {
            validateGroupMembership(request);
        }

        SplitStrategy strategy = splitStrategyFactory.get(request.getSplitType());
        List<Split> splits = strategy.calculateSplits(request);
        validateSplitsSum(request.getAmount(), splits);

        Expense expense = new Expense(
                UUID.randomUUID().toString(),
                request.getDescription(),
                request.getAmount(),
                request.getPaidByUserId(),
                request.getSplitType(),
                splits,
                request.getGroupId()
        );
        applyToBalanceSheet(expense);
        return expenses.save(expense);
    }

    public Settlement settle(String fromUserId, String toUserId, Money amount) {
        userService.get(fromUserId);
        userService.get(toUserId);
        Settlement settlement = new Settlement(UUID.randomUUID().toString(), fromUserId, toUserId, amount);
        balanceSheet.settle(fromUserId, toUserId, amount);
        return settlement;
    }

    public List<Expense> listExpenses() {
        return expenses.findAll();
    }

    private void applyToBalanceSheet(Expense expense) {
        for (Split split : expense.getSplits()) {
            balanceSheet.addDebt(split.getUserId(), expense.getPaidByUserId(), split.getAmount());
        }
    }

    private void validateGroupMembership(ExpenseRequest request) {
        Group group = groupService.get(request.getGroupId());
        if (!group.hasMember(request.getPaidByUserId())) {
            throw new SplitwiseException("Payer is not a member of group " + group.getName());
        }
        for (String participantId : request.getParticipantIds()) {
            if (!group.hasMember(participantId)) {
                throw new SplitwiseException("Participant " + participantId + " is not in group " + group.getName());
            }
        }
    }

    private static void validateParticipantsUnique(List<String> participantIds) {
        Set<String> unique = new HashSet<>(participantIds);
        if (unique.size() != participantIds.size()) {
            throw new InvalidSplitException("Participants must be unique");
        }
    }

    private static void validateSplitsSum(Money total, List<Split> splits) {
        Money sum = Money.ZERO;
        for (Split split : splits) {
            sum = sum.add(split.getAmount());
        }
        if (!sum.equals(total)) {
            throw new InvalidSplitException("Splits " + sum + " do not add up to " + total);
        }
    }
}
