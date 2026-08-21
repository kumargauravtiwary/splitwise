package com.splitwise.service;

import com.splitwise.factory.SplitStrategyFactory;
import com.splitwise.model.Balance;
import com.splitwise.model.Expense;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Group;
import com.splitwise.model.Money;
import com.splitwise.model.Settlement;
import com.splitwise.model.User;
import com.splitwise.repository.InMemoryExpenseRepository;
import com.splitwise.repository.InMemoryGroupRepository;
import com.splitwise.repository.InMemoryUserRepository;

import java.util.Collection;
import java.util.List;

/**
 * Facade over user, group, expense, and balance services — the public API
 * of the Splitwise system.
 */
public final class SplitwiseApp {

    private final UserService userService;
    private final GroupService groupService;
    private final ExpenseService expenseService;
    private final BalanceSheet balanceSheet;
    private final DebtSimplifier debtSimplifier;

    public SplitwiseApp() {
        this.userService = new UserService(new InMemoryUserRepository());
        this.groupService = new GroupService(new InMemoryGroupRepository(), userService);
        this.balanceSheet = new BalanceSheet();
        this.debtSimplifier = new DebtSimplifier();
        this.expenseService = new ExpenseService(
                new InMemoryExpenseRepository(),
                userService,
                groupService,
                balanceSheet,
                new SplitStrategyFactory()
        );
    }

    public User registerUser(String name, String email) {
        return userService.register(name, email);
    }

    public Collection<User> listUsers() {
        return userService.list();
    }

    public User getUser(String userId) {
        return userService.get(userId);
    }

    public Group createGroup(String name, List<String> memberIds) {
        return groupService.create(name, memberIds);
    }

    public Group addMember(String groupId, String userId) {
        return groupService.addMember(groupId, userId);
    }

    public Expense addExpense(ExpenseRequest request) {
        return expenseService.addExpense(request);
    }

    public Settlement settle(String fromUserId, String toUserId, Money amount) {
        return expenseService.settle(fromUserId, toUserId, amount);
    }

    public List<Balance> balancesFor(String userId) {
        userService.get(userId);
        return balanceSheet.getBalancesForUser(userId);
    }

    public List<Balance> allBalances() {
        return balanceSheet.getAllPositiveBalances();
    }

    public List<Balance> simplifyDebts() {
        return debtSimplifier.simplify(balanceSheet.getAllPositiveBalances());
    }

    public Money netBalance(String userId) {
        userService.get(userId);
        return balanceSheet.netBalance(userId);
    }

    public List<Expense> listExpenses() {
        return expenseService.listExpenses();
    }
}
