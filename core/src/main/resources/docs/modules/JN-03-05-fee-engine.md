### Fee Calculation Engine
Ticket no. (`JN-03-05`)

Dynamically calculates and records transaction fees prior to transaction execution.

- **Configuration**: Binds fee rules per gateway and transaction type from application.yml via Spring @ConfigurationProperties
- **Strategies**:    Evaluates fees using three formula types: FLAT, PERCENTAGE, or COMBINED
- **Persistence**:   Saves fees as distinct FEE transactions linked to parent transactions via metadata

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

- **Independent Transaction:** Saved as a distinct row in `transactions` with `type = FEE`.
- **Metadata Linkage:** Linked to parent transaction via JSON metadata (`{"parent_transaction_id": "<parent_uuid>"}`).
- **Double-Entry Postings:**
  - **Parent:** Debits source wallet / Credits destination wallet (principal amount).
  - **Fee:** Debits source wallet / Credits platform revenue account (fee amount).
