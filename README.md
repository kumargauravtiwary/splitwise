# Splitwise LLD — Java System Design Practice

Interview-style expense splitting in Java: users, groups, split strategies, a pairwise balance sheet, settlement, and greedy debt simplification.

## Quick Start

```bash
cd splitwise-lld
mvn test
mvn exec:java -Dexec.mainClass="com.splitwise.SplitwiseApplication"
```

## Architecture

```
com.splitwise
├── model/           User, Group, Expense, Split, Money, ExpenseRequest
├── strategy/        Equal / Exact / Percentage / Share
├── factory/         SplitStrategyFactory
├── repository/      In-memory stores behind interfaces
├── service/         User, Group, Expense, BalanceSheet, DebtSimplifier, SplitwiseApp
├── exception/
└── SplitwiseApplication   Demo scenario
```

## Design Patterns

| Pattern | Where | Why |
|---------|-------|-----|
| **Strategy** | `SplitStrategy` | Split math varies; adding SHARE did not touch expense persistence |
| **Factory** | `SplitStrategyFactory` | Maps `SplitType` to a strategy |
| **Builder** | `ExpenseRequest.Builder` | Only the fields for the chosen split type are required |
| **Repository** | `*Repository` | Swap in-memory maps for a DB without changing services |
| **Facade** | `SplitwiseApp` | Single API for the demo / tests |

## Core flows

1. **Add expense** — validate users (and group membership) → strategy computes `Split`s (must sum to total) → each participant owes the payer their share → ledger updated.
2. **Balance sheet** — `sheet[A][B] > 0` means A owes B. The reverse entry is the negation so lookups are O(1) and nets cancel when A and B owe each other.
3. **Settle** — A pays B `X` by subtracting that debt (can overpay and reverse the edge).
4. **Simplify** — collapse pairwise edges to net credit/debit per user, then greedily match largest debtor to largest creditor. Optimal min-cash-flow is NP-hard; this is the usual interview approximation.

Money is stored as **integer cents** so `100 / 3` becomes `33.34 + 33.33 + 33.33` instead of floating-point residue.

## LLD talking points

- Why Strategy over a `switch` in `ExpenseService`
- Remainder handling for equal / percentage splits
- Graph vs pairwise map for balances; simplify vs show raw IOUs
- Extending to **multiple payers**, **comments/receipts**, **activity log**, **concurrency** (one lock per user pair), persistence

## Example (from the demo)

Alice pays 300 equally for A/B/C → Bob and Charlie each owe Alice 100. Further expenses and a settlement print pairwise balances and a simplified payment plan.
