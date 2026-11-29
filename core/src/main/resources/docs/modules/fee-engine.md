### Fee Calculation Engine

Dynamically calculates and records transaction fees prior to transaction execution.

- **Configuration**: Binds fee rules per gateway and transaction type from application.yml via Spring @ConfigurationProperties
- **Strategies**:    Evaluates fees using three formula types: FLAT, PERCENTAGE, or COMBINED
- **Persistence**:   Stores the fee on the transaction itself (`fee_amount`) and books it to the fee wallet in the ledger

---

### Flowchart of Fee Calculation Engine
```mermaid
flowchart LR
   A([Initiate Request]) --> B[Resolve Gateway]
   B --> C[Lookup Rule]
   C --> D{Found?}
   D -- Yes --> E[Extract Rule]
   D -- No --> F[Apply Default]
   E --> G[Calculate Fee]
   F --> G
   G --> H{Balance >= Total?}
   H -- No --> I[Return 422]
   H -- Yes --> J[Save DB Transaction]
   J --> K([Return Response])
```

---

### Configuration Specification
Fee rules are defined in application.yml and matched using normalized, case-insensitive gateway names and TransactionType enums

```yaml
fee-config:
  gateways:
    # Source-specific rules (paymongo:gcash)
    paymongo:gcash:
      DEPOSIT:
        type: PERCENTAGE
        percentage: 2.00
        fee-floor: 5.00
    # Provider-wide rules
    paymongo:
      DEPOSIT:
        type: COMBINED
        flat-amount: 15.00
        percentage: 3.50
        fee-cap: 150.00
    stripe:
      DEPOSIT:
        type: COMBINED
        flat-amount: 15.00
        percentage: 3.50
  default-rule:
    type: FLAT
    flat-amount: 0.00
```

---

### Fee Calculation Strategies
| Strategy (`FeeType`) | Formula                                        | Description                                                       | Example ($100 Amount) |
|:---------------------|:-----------------------------------------------|:------------------------------------------------------------------|:----------------------|
| FLAT                 | Fee = FlatAmount                               | Applies a fixed currency charge                                   | Flat $1.50 -> $1.50   |
| PERCENTAGE           | Fee = Amount * (Percentage / 100)              | Applies a proportional rate rounded to 2 decimal places (HALF_UP) | 2.5% rate -> $2.50    |
| COMBINED             | Fee = FlatAmount + (Amount * Percentage / 100) | Combines fixed and percentage charges                             | $0.30 + 2.9% -> $3.20 |

---

### Accounting & Ledger Principles

A fee is not a separate transaction. It is recorded in `transactions.fee_amount` on the transaction that charged it, and the same transaction's ledger entries move it to the fee wallet (`juno.fee-wallet-id`), so every transaction's entries still sum to zero.

| Transaction | Who pays | Ledger entries |
|-------------|----------|----------------|
| **Transfer** | Sender, on top of the amount | sender → receiver (amount), sender → fee wallet (fee) |
| **Deposit**  | Taken out of the amount | float → wallet (amount − fee), float → fee wallet (fee) |
| **Withdrawal** | Wallet, on top of the amount | wallet → hold (amount + fee) when created; on payout, hold → float (amount) and hold → fee wallet (fee) |

Transfers and withdrawals check the wallet can cover `amount + fee` before anything is written.
