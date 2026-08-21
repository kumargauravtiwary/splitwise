package com.splitwise;

import com.splitwise.exception.InvalidSplitException;
import com.splitwise.model.Balance;
import com.splitwise.model.ExpenseRequest;
import com.splitwise.model.Money;
import com.splitwise.model.SplitType;
import com.splitwise.model.User;
import com.splitwise.service.SplitwiseApp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SplitwiseAppTest {

    private SplitwiseApp app;
    private User alice;
    private User bob;
    private User charlie;

    @BeforeEach
    void setUp() {
        app = new SplitwiseApp();
        alice = app.registerUser("Alice", "alice@test.com");
        bob = app.registerUser("Bob", "bob@test.com");
        charlie = app.registerUser("Charlie", "charlie@test.com");
    }

    @Test
    void equalSplitAssignsRemainderCentsToFirstParticipants() {
        app.addExpense(ExpenseRequest.builder()
                .description("Snacks")
                .amount(Money.of("100"))
                .paidBy(alice.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(alice.getId(), bob.getId(), charlie.getId()))
                .build());

        assertEquals(Money.of("33.33"), owed(bob, alice));
        assertEquals(Money.of("33.33"), owed(charlie, alice));
        assertEquals(Money.of("66.66"), app.netBalance(alice.getId()));
    }

    @Test
    void exactSplitUpdatesBalances() {
        app.addExpense(ExpenseRequest.builder()
                .description("Taxi")
                .amount(Money.of("100"))
                .paidBy(alice.getId())
                .splitType(SplitType.EXACT)
                .participants(List.of(bob.getId(), charlie.getId()))
                .exactAmounts(List.of(Money.of("70"), Money.of("30")))
                .build());

        assertEquals(Money.of("70"), owed(bob, alice));
        assertEquals(Money.of("30"), owed(charlie, alice));
    }

    @Test
    void exactSplitRejectsMismatchedTotal() {
        ExpenseRequest request = ExpenseRequest.builder()
                .description("Bad")
                .amount(Money.of("100"))
                .paidBy(alice.getId())
                .splitType(SplitType.EXACT)
                .participants(List.of(bob.getId(), charlie.getId()))
                .exactAmounts(List.of(Money.of("70"), Money.of("20")))
                .build();

        assertThrows(InvalidSplitException.class, () -> app.addExpense(request));
    }

    @Test
    void percentageSplit() {
        app.addExpense(ExpenseRequest.builder()
                .description("Hotel")
                .amount(Money.of("200"))
                .paidBy(alice.getId())
                .splitType(SplitType.PERCENTAGE)
                .participants(List.of(bob.getId(), charlie.getId()))
                .percentages(List.of(new BigDecimal("40"), new BigDecimal("60")))
                .build());

        assertEquals(Money.of("80"), owed(bob, alice));
        assertEquals(Money.of("120"), owed(charlie, alice));
    }

    @Test
    void shareSplit() {
        app.addExpense(ExpenseRequest.builder()
                .description("Groceries")
                .amount(Money.of("400"))
                .paidBy(alice.getId())
                .splitType(SplitType.SHARE)
                .participants(List.of(alice.getId(), bob.getId(), charlie.getId()))
                .shares(List.of(1, 2, 1))
                .build());

        assertEquals(Money.of("200"), owed(bob, alice));
        assertEquals(Money.of("100"), owed(charlie, alice));
        assertEquals(Money.of("300"), app.netBalance(alice.getId()));
    }

    @Test
    void settlementReducesDebt() {
        app.addExpense(ExpenseRequest.builder()
                .description("Dinner")
                .amount(Money.of("90"))
                .paidBy(alice.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(alice.getId(), bob.getId(), charlie.getId()))
                .build());

        app.settle(bob.getId(), alice.getId(), Money.of("20"));
        assertEquals(Money.of("10"), owed(bob, alice));
        assertEquals(Money.of("30"), owed(charlie, alice));
    }

    @Test
    void groupExpenseRejectsNonMembers() {
        User diana = app.registerUser("Diana", "diana@test.com");
        var group = app.createGroup("Trip", List.of(alice.getId(), bob.getId()));

        ExpenseRequest request = ExpenseRequest.builder()
                .description("Dinner")
                .amount(Money.of("50"))
                .paidBy(alice.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(alice.getId(), diana.getId()))
                .groupId(group.getId())
                .build();

        assertThrows(RuntimeException.class, () -> app.addExpense(request));
    }

    @Test
    void simplifyDebtsMatchesLargestDebtorToLargestCreditor() {
        User diana = app.registerUser("Diana", "diana@test.com");
        app.addExpense(ExpenseRequest.builder()
                .description("A paid for B")
                .amount(Money.of("50"))
                .paidBy(alice.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(bob.getId()))
                .build());
        app.addExpense(ExpenseRequest.builder()
                .description("B paid for C")
                .amount(Money.of("50"))
                .paidBy(bob.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(charlie.getId()))
                .build());
        app.addExpense(ExpenseRequest.builder()
                .description("C paid for D")
                .amount(Money.of("50"))
                .paidBy(charlie.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(diana.getId()))
                .build());

        List<Balance> simplified = app.simplifyDebts();
        assertEquals(1, simplified.size());
        assertEquals(diana.getId(), simplified.get(0).getFromUserId());
        assertEquals(alice.getId(), simplified.get(0).getToUserId());
        assertEquals(Money.of("50"), simplified.get(0).getAmount());
    }

    @Test
    void duplicateEmailIsRejected() {
        assertThrows(RuntimeException.class, () -> app.registerUser("Other", "alice@test.com"));
    }

    @Test
    void percentagesMustSumTo100() {
        ExpenseRequest request = ExpenseRequest.builder()
                .description("Bad")
                .amount(Money.of("100"))
                .paidBy(alice.getId())
                .splitType(SplitType.PERCENTAGE)
                .participants(List.of(bob.getId(), charlie.getId()))
                .percentages(List.of(new BigDecimal("40"), new BigDecimal("40")))
                .build();
        assertThrows(InvalidSplitException.class, () -> app.addExpense(request));
    }

    @Test
    void allBalancesAreEmptyWhenSettledInFull() {
        app.addExpense(ExpenseRequest.builder()
                .description("Coffee")
                .amount(Money.of("20"))
                .paidBy(alice.getId())
                .splitType(SplitType.EQUAL)
                .participants(List.of(bob.getId()))
                .build());
        app.settle(bob.getId(), alice.getId(), Money.of("20"));
        assertTrue(app.allBalances().isEmpty());
        assertEquals(Money.ZERO, app.netBalance(alice.getId()));
    }

    private Money owed(User from, User to) {
        return app.allBalances().stream()
                .filter(b -> b.getFromUserId().equals(from.getId()) && b.getToUserId().equals(to.getId()))
                .map(Balance::getAmount)
                .findFirst()
                .orElse(Money.ZERO);
    }
}
