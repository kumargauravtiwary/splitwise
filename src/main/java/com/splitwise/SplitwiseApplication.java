package com.splitwise;

import com.splitwise.model.Balance;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Group;
import com.splitwise.model.Money;
import com.splitwise.model.SplitType;
import com.splitwise.model.User;
import com.splitwise.service.SplitwiseApp;

import java.math.BigDecimal;
import java.util.List;

public final class SplitwiseApplication {

    public static void main(String[] args) {
        SplitwiseApp app = new SplitwiseApp();

        User alice = app.registerUser("Alice", "alice@example.com");
        User bob = app.registerUser("Bob", "bob@example.com");
        User charlie = app.registerUser("Charlie", "charlie@example.com");
        User diana = app.registerUser("Diana", "diana@example.com");

        Group trip = app.createGroup("Goa Trip", List.of(alice.getId(), bob.getId(), charlie.getId()));

        System.out.println("=== Equal split: Alice pays 300 for dinner (A/B/C) ===");
        app.addExpense(ExpenseRequest.builder()
                .description("Dinner")
                .amount(Money.of("300"))
                .paidBy(alice.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(alice.getId(), bob.getId(), charlie.getId()))
                .groupId(trip.getId())
                .build());
        printBalances(app, alice, bob, charlie, diana);

        System.out.println("=== Exact split: Bob pays 100 cab (Bob 40, Charlie 60) ===");
        app.addExpense(ExpenseRequest.builder()
                .description("Cab")
                .amount(Money.of("100"))
                .paidBy(bob.getId())
                .splitType(SplitType.EXACT)
                .participants(List.of(bob.getId(), charlie.getId()))
                .exactAmounts(List.of(Money.of("40"), Money.of("60")))
                .groupId(trip.getId())
                .build());
        printBalances(app, alice, bob, charlie, diana);

        System.out.println("=== Percentage split: Charlie pays 200 hotel (A 40%, B 60%) ===");
        app.addExpense(ExpenseRequest.builder()
                .description("Hotel")
                .amount(Money.of("200"))
                .paidBy(charlie.getId())
                .splitType(SplitType.PERCENTAGE)
                .participants(List.of(alice.getId(), bob.getId()))
                .percentages(List.of(new BigDecimal("40"), new BigDecimal("60")))
                .groupId(trip.getId())
                .build());
        printBalances(app, alice, bob, charlie, diana);

        System.out.println("=== Share split: Diana pays 400 groceries with A,B,D (1:2:1) ===");
        app.addExpense(ExpenseRequest.builder()
                .description("Groceries")
                .amount(Money.of("400"))
                .paidBy(diana.getId())
                .splitType(SplitType.SHARE)
                .participants(List.of(alice.getId(), bob.getId(), diana.getId()))
                .shares(List.of(1, 2, 1))
                .build());
        printBalances(app, alice, bob, charlie, diana);

        System.out.println("=== Simplified debts (min cash-flow) ===");
        for (Balance balance : app.simplifyDebts()) {
            System.out.println("  " + name(app, balance.getFromUserId())
                    + " pays " + name(app, balance.getToUserId())
                    + " " + balance.getAmount());
        }

        System.out.println("\n=== Bob settles 50 with Alice ===");
        app.settle(bob.getId(), alice.getId(), Money.of("50"));
        printBalances(app, alice, bob, charlie, diana);
    }

    private static void printBalances(SplitwiseApp app, User... users) {
        System.out.println("Pairwise balances:");
        List<Balance> all = app.allBalances();
        if (all.isEmpty()) {
            System.out.println("  (none)");
        }
        for (Balance balance : all) {
            System.out.println("  " + name(app, balance.getFromUserId())
                    + " owes " + name(app, balance.getToUserId())
                    + " " + balance.getAmount());
        }
        System.out.print("Net: ");
        for (User user : users) {
            System.out.print(user.getName() + "=" + app.netBalance(user.getId()) + "  ");
        }
        System.out.println("\n");
    }

    private static String name(SplitwiseApp app, String userId) {
        return app.getUser(userId).getName();
    }
}
