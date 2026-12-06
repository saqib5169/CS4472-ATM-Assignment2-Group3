# Assignment 2: White-Box Testing Report

**Testing target:** `bank.utils.FeesCalculator`  
**Submission phase:** `phase:tests`

This report presents the structural analysis, specification-derived test cases, execution results, coverage evidence, and fault localization for withdrawal, deposit, and transfer. The three operations are tested using backward program slicing, data-flow (DU-path) testing, and basis path testing, respectively.

The implementation determines the structure to exercise; the Assignment 2 business requirements independently determine the expected fees. Tests invoke the calculation methods directly. No production fixes are part of this testing phase.

## 1. Process, Analysis Artifacts, and Assumptions

### 1.1 Withdrawal — Program Slicing (`calculateWithdrawalFee`)

**Testing target:** `bank.utils.FeesCalculator.calculateWithdrawalFee()`

**Testing technique:** Backward program slicing

**Slicing criterion:** `FinalUse(fee)` at line 30.

For the withdrawal operation, we used backward program slicing to identify the statements that influence the final value of `fee`. We started at the return statement on line 30 and worked backwards through the method, identifying both data and control dependencies.

The returned fee depends directly on the withdrawal amount and the `feePercentage` variable through the calculation on line 28. There are five possible assignments to `feePercentage`, depending on the customer's student status, the day of the transaction, and the account balance.

The conditional statements were included in the slice because they control which assignment to `feePercentage` is executed. Although these statements do not directly modify `fee`, they influence its final value.

The resulting slice contains all substantive statements in the withdrawal method.

#### Computed Slice

| ID | Line | Statement | Reason for Inclusion |
|---|---:|---|---|
| S1 | 8 | `double feePercentage;` | Declares the variable used to calculate the fee. |
| S2 | 10 | `if (student)` | Determines which fee calculation logic is executed. |
| S3 | 12 | Saturday or Sunday condition (`Calendar.SATURDAY` or `Calendar.SUNDAY`) | Determines whether a student pays a withdrawal fee. |
| S4 | 13 | `feePercentage = 0.0;` | Defines the student weekend percentage. |
| S5 | 15 | `feePercentage = 0.001;` | Defines the student weekday percentage. |
| S6 | 18 | `if (accountBalance < 1000.00)` | Controls the low-balance fee assignment. |
| S7 | 19 | `feePercentage = 0.002;` | Defines the low-balance percentage. |
| S8 | 20 | `else if (accountBalance < 10000.00)` | Distinguishes medium and high account balances. |
| S9 | 21 | `feePercentage = 0.001;` | Defines the medium-balance percentage. |
| S10 | 23 | `feePercentage = 0.0;` | Defines the high-balance percentage. |
| S11 | 28 | `double fee = amount * feePercentage;` | Directly calculates the returned fee. |
| S12 | 30 | `return fee;` | Represents the slicing criterion. |

Using source line numbers, the backward slice is:

`S = {8, 10, 12, 13, 15, 18, 19, 20, 21, 23, 28, 30}`

#### Data and Control Dependencies

The data dependencies were identified as follows:

- Line 30 depends on the definition of `fee` at line 28.
- Line 28 depends on the input `amount` and the reaching definition of `feePercentage`.
- The possible reaching definitions of `feePercentage` occur at lines 13, 15, 19, 21, and 23.
- The formal parameters at line 6 (`amount`, `accountBalance`, `student`, and `dayOfWeek`) are the input dependencies; the slice retains the method signature when represented as Java code.

The control dependencies were identified as follows:

- Line 10 determines whether the student or non-student logic is executed.
- Line 12 controls the assignments at lines 13 and 15.
- Line 18 controls the assignment at line 19 and whether the condition at line 20 is evaluated.
- Line 20 controls the assignments at lines 21 and 23.

#### Assumptions

- The withdrawal amount and account balance are valid monetary values.
- Saturday and Sunday represent weekend transactions, while Monday represents a weekday.
- The expected fees are calculated independently using the Assignment 2 business requirements.
- A floating-point tolerance of `0.000001` is used when comparing expected and actual results.
- The specification does not explicitly define the withdrawal fee for a non-student with a balance of exactly $10,000. This value was excluded from testing to avoid assuming an unspecified requirement.
- The target method is tested directly because it receives all necessary inputs through its parameters and does not require external dependencies.
- No rounding operation exists in the provided withdrawal implementation, so no rounding-related statements were included.

### 1.2 Deposit — Data-Flow / DU-Path Testing (`calculateDepositInterest`)

#### Process and Assumptions

The analysis focused on `interestPercentage` within `calculateDepositInterest`. Definitions and uses of the variable were identified, and the control flow was mapped from lines 33–73. Decisions occur at nodes 37, 39, 41, 47, 54, 55 and 61, which led to V(G) being 8. The variable was defined at nodes 42, 44, 48, 50, 56, 58, 62 and 64, with one c-use at node 70. There is no other definition between any definition node and node 70, so every DU-path is def-clear, and all of the paths converge at node 70. Because there is only one use, All-Defs, All-Uses and All-DU-Paths require the same 8 test cases. One set of test inputs was chosen per DU-path to force each branch to execute, and the expected values from the specification were compared with the actual values returned.

The assumptions for this analysis were that the fee is the value the method returns, amounts and balances are always non-negative, the thresholds are strict (`>`), and doubles are compared with a tolerance of 0.001. The boundary values (100, 1000, 5000, 500 and 10000) are not required for DU coverage, so we checked them by inspecting the code instead; all of them use strict `>` like the specification.

The sole computational use is `double interest = amount * interestPercentage;` (line 70). The return at line 72 uses `interest`, not `interestPercentage`. Line 35 is an uninitialized declaration, not a value-defining assignment. The entry-to-use routes below show the conditions needed to reach each definition; the DU-path itself starts at the definition.

#### DU-Path Table

| DU-path | Def node | Use node | Entry-to-use route | DU-path (definition to use) | Def-clear | Feasible |
|---|---|---|---|---|---|---|
| DU1 | 42 | 70 | 35→37→39→41→42→70 | 42→70 | Y | Y |
| DU2 | 44 | 70 | 35→37→39→41→44→70 | 44→70 | Y | Y |
| DU3 | 48 | 70 | 35→37→39→47→48→70 | 48→70 | Y | Y |
| DU4 | 50 | 70 | 35→37→39→47→50→70 | 50→70 | Y | Y |
| DU5 | 56 | 70 | 35→37→54→55→56→70 | 56→70 | Y | Y |
| DU6 | 58 | 70 | 35→37→54→55→58→70 | 58→70 | Y | Y |
| DU7 | 62 | 70 | 35→37→54→61→62→70 | 62→70 | Y | Y |
| DU8 | 64 | 70 | 35→37→54→61→64→70 | 64→70 | Y | Y |

The eight reaching definitions assign the following implementation multipliers (these are source values, not the test oracle):

| Definition line | Assigned value |
|---:|---:|
| 42 | `0.01` |
| 44 | `0.005` |
| 48 | `0.005` |
| 50 | `0.002` |
| 56 | `0.01` |
| 58 | `0.005` |
| 62 | `0.005` |
| 64 | `0.0` |

Each test in Section 2.2 reaches its selected definition through the corresponding route and then executes line 70 without an intervening redefinition. Together, these cases cover all eight definition-to-use paths (8/8).


### 1.3 Transfer — Basis Path Testing (`calculateTransferFee`)

#### Process and Assumptions
1. **Structural source of truth:** The control-flow graph (CFG) was constructed directly from `bank.utils.FeesCalculator.calculateTransferFee(double amount, double fromAccountBalance, double toAccountBalance, boolean student)`. Sequential non-branching statements were grouped into basic blocks (`N1`–`N32`).
2. **Cyclomatic complexity:** Every `if` predicate in `calculateTransferFee` is a single simple boolean expression (no compound `&&` or `||` operators), so each decision node adds exactly 1 to cyclomatic complexity.
3. **Basis path independence:** Because the method forms a complete binary decision tree of depth 4 with no loops or shared internal branches, all 16 entry-to-exit paths are linearly independent—each traverses a unique leaf assignment node (`N16`–`N31`) and a unique incoming edge to the exit block (`N32`). Executing all 16 basis paths guarantees **100% statement coverage** and **100% branch coverage** of `calculateTransferFee`.
4. **Input selection:** Representative interior values (`50.0` vs. `200.0` for `amount`; `500.0` vs. `1500.0` for `fromAccountBalance` and `toAccountBalance`) were chosen to cleanly satisfy each predicate without floating-point boundary ambiguity.
5. **Oracle and tolerance:** Expected fee values are calculated strictly from the Assignment 2 fee specification (`amount * specRate`), not from the source code, and asserted with a floating-point tolerance (`DELTA = 1e-6`).
6. **Input validation scope:** Negative or invalid monetary inputs are outside the scope of this CFG because `calculateTransferFee` contains no input-validation branches.

#### Basic-Block Node Mapping

| Node | Line(s) | Statement / Predicate | Outgoing Edges |
|---|---|---|---|
| **N1** | 77–79 | `double feePercentage; if (student)` | T → N2, F → N9 |
| **N2** | 80 | `if (amount < 100.00)` | T → N3, F → N6 |
| **N3** | 81 | `if (fromAccountBalance < 1000.00)` | T → N4, F → N5 |
| **N4** | 82 | `if (toAccountBalance < 1000.00)` | T → N16, F → N17 |
| **N5** | 88 | `if (toAccountBalance < 1000.00)` | T → N18, F → N19 |
| **N6** | 95 | `if (fromAccountBalance < 1000.00)` | T → N7, F → N8 |
| **N7** | 96 | `if (toAccountBalance < 1000.00)` | T → N20, F → N21 |
| **N8** | 102 | `if (toAccountBalance < 1000.00)` | T → N22, F → N23 |
| **N9** | 110 | `if (amount < 100.00)` | T → N10, F → N13 |
| **N10** | 111 | `if (fromAccountBalance < 1000.00)` | T → N11, F → N12 |
| **N11** | 112 | `if (toAccountBalance < 1000.00)` | T → N24, F → N25 |
| **N12** | 118 | `if (toAccountBalance < 1000.00)` | T → N26, F → N27 |
| **N13** | 125 | `if (fromAccountBalance < 1000.00)` | T → N14, F → N15 |
| **N14** | 126 | `if (toAccountBalance < 1000.00)` | T → N28, F → N29 |
| **N15** | 132 | `if (toAccountBalance < 1000.00)` | T → N30, F → N31 |
| **N16** | 83 | `feePercentage = 0.01;` | → N32 |
| **N17** | 85 | `feePercentage = 0.005;` | → N32 |
| **N18** | 89 | `feePercentage = 0.05;` | → N32 |
| **N19** | 91 | `feePercentage = 0.025;` | → N32 |
| **N20** | 97 | `feePercentage = 0.005;` | → N32 |
| **N21** | 99 | `feePercentage = 0.0025;` | → N32 |
| **N22** | 103 | `feePercentage = 0.025;` | → N32 |
| **N23** | 105 | `feePercentage = 0.0125;` | → N32 |
| **N24** | 113 | `feePercentage = 0.02;` | → N32 |
| **N25** | 115 | `feePercentage = 0.01;` | → N32 |
| **N26** | 119 | `feePercentage = 0.1;` | → N32 |
| **N27** | 121 | `feePercentage = 0.05;` | → N32 |
| **N28** | 127 | `feePercentage = 0.01;` | → N32 |
| **N29** | 129 | `feePercentage = 0.005;` | → N32 |
| **N30** | 133 | `feePercentage = 0.05;` | → N32 |
| **N31** | 135 | `feePercentage = 0.055;` | → N32 |
| **N32** | 142–144 | `double fee = amount * feePercentage; return fee;` | Exit |

#### Control-Flow Graph (CFG)

```mermaid
flowchart TD
    N1["N1: if (student)"] -->|T| N2["N2: amount < 100"]
    N1 -->|F| N9["N9: amount < 100"]

    N2 -->|T| N3["N3: from < 1000"]
    N2 -->|F| N6["N6: from < 1000"]
    N3 -->|T| N4["N4: to < 1000"]
    N3 -->|F| N5["N5: to < 1000"]
    N6 -->|T| N7["N7: to < 1000"]
    N6 -->|F| N8["N8: to < 1000"]

    N4 -->|T| N16["N16: 0.01"]
    N4 -->|F| N17["N17: 0.005"]
    N5 -->|T| N18["N18: 0.05"]
    N5 -->|F| N19["N19: 0.025"]
    N7 -->|T| N20["N20: 0.005"]
    N7 -->|F| N21["N21: 0.0025"]
    N8 -->|T| N22["N22: 0.025"]
    N8 -->|F| N23["N23: 0.0125"]

    N9 -->|T| N10["N10: from < 1000"]
    N9 -->|F| N13["N13: from < 1000"]
    N10 -->|T| N11["N11: to < 1000"]
    N10 -->|F| N12["N12: to < 1000"]
    N13 -->|T| N14["N14: to < 1000"]
    N13 -->|F| N15["N15: to < 1000"]

    N11 -->|T| N24["N24: 0.02"]
    N11 -->|F| N25["N25: 0.01"]
    N12 -->|T| N26["N26: 0.1"]
    N12 -->|F| N27["N27: 0.05"]
    N14 -->|T| N28["N28: 0.01"]
    N14 -->|F| N29["N29: 0.005"]
    N15 -->|T| N30["N30: 0.05"]
    N15 -->|F| N31["N31: 0.055"]

    N16 & N17 & N18 & N19 & N20 & N21 & N22 & N23 --> N32["N32: fee = amount * feePercentage; return fee"]
    N24 & N25 & N26 & N27 & N28 & N29 & N30 & N31 --> N32
```

#### Cyclomatic Complexity $V(G)$
- **Nodes ($N$):** 32 (`N1`–`N32`)
- **Edges ($E$):** 46 (30 decision edges + 16 edges into `N32`)
- **Predicate Nodes ($P$):** 15 (`N1`–`N15`)
- **Formula 1 (Edges/Nodes):** $V(G) = E - N + 2 = 46 - 32 + 2 = 16$
- **Formula 2 (Predicates):** $V(G) = P + 1 = 15 + 1 = 16$
- **Formula 3 (Regions):** $R = 16$ (15 bounded regions + 1 outer region)

#### Basis Path Set
- **BP1:** `N1 → N2 → N3 → N4 → N16 → N32`
- **BP2:** `N1 → N2 → N3 → N4 → N17 → N32`
- **BP3:** `N1 → N2 → N3 → N5 → N18 → N32`
- **BP4:** `N1 → N2 → N3 → N5 → N19 → N32`
- **BP5:** `N1 → N2 → N6 → N7 → N20 → N32`
- **BP6:** `N1 → N2 → N6 → N7 → N21 → N32`
- **BP7:** `N1 → N2 → N6 → N8 → N22 → N32`
- **BP8:** `N1 → N2 → N6 → N8 → N23 → N32`
- **BP9:** `N1 → N9 → N10 → N11 → N24 → N32`
- **BP10:** `N1 → N9 → N10 → N11 → N25 → N32`
- **BP11:** `N1 → N9 → N10 → N12 → N26 → N32`
- **BP12:** `N1 → N9 → N10 → N12 → N27 → N32`
- **BP13:** `N1 → N9 → N13 → N14 → N28 → N32`
- **BP14:** `N1 → N9 → N13 → N14 → N29 → N32`
- **BP15:** `N1 → N9 → N13 → N15 → N30 → N32`
- **BP16:** `N1 → N9 → N13 → N15 → N31 → N32`

---

## 2. Test Cases

### 2.1 Withdrawal Test Cases

Five mutually exclusive fee percentage assignments were identified in the computed slice. Therefore, at least five test cases are needed to execute every assignment.

We included a sixth test case to independently test Saturday and Sunday. This was done because the weekend condition uses a short-circuit OR operator. Testing only Saturday would leave one outcome of the Sunday comparison uncovered.

A withdrawal amount of $200 was used consistently so that the effects of different fee percentages could be compared easily.

| Test ID | Amount ($) | Balance ($) | Student | Day | Expected Rate | Expected Fee ($) |
|---|---:|---:|---|---|---:|---:|
| W01 | 200 | 5000 | Yes | Saturday | 0% | 0.00 |
| W02 | 200 | 5000 | Yes | Sunday | 0% | 0.00 |
| W03 | 200 | 5000 | Yes | Monday | 0.1% | 0.20 |
| W04 | 200 | 500 | No | Monday | 0.2% | 0.40 |
| W05 | 200 | 1000 | No | Monday | 0.1% | 0.20 |
| W06 | 200 | 15000 | No | Monday | 0% | 0.00 |

#### Structural Justification

| Test ID | Slice Elements Covered | Justification |
|---|---|---|
| W01 | S1, S2, S3, S4, S11, S12 | Executes the weekend assignment through the Saturday operand of the condition. |
| W02 | S1, S2, S3, S4, S11, S12 | Executes the weekend assignment when the Saturday comparison is false and the Sunday comparison is true. |
| W03 | S1, S2, S3, S5, S11, S12 | Executes the weekday assignment when both weekend comparisons are false. |
| W04 | S1, S2, S6, S7, S11, S12 | Executes the non-student assignment for balances below $1,000. |
| W05 | S1, S2, S6, S8, S9, S11, S12 | Executes the medium-balance assignment and tests the boundary at $1,000. |
| W06 | S1, S2, S6, S8, S10, S11, S12 | Executes the high-balance assignment after both balance comparisons evaluate to false. |

#### Slice Coverage Matrix

| Test | S1 | S2 | S3 | S4 | S5 | S6 | S7 | S8 | S9 | S10 | S11 | S12 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| W01 | X | X | X | X | | | | | | | X | X |
| W02 | X | X | X | X | | | | | | | X | X |
| W03 | X | X | X | | X | | | | | | X | X |
| W04 | X | X | | | | X | X | | | | X | X |
| W05 | X | X | | | | X | | X | X | | X | X |
| W06 | X | X | | | | X | | X | | X | X | X |

All 12 source-level slice elements are accounted for by the six test cases. The declaration S1 is retained for source completeness; the other 11 elements are executable and all are covered.

### 2.2 Deposit Test Cases

| Test ID | DU-path | Student | Amount | Balance | Spec clause | Expected fee |
|---|---|---|---|---|---|---|
| TC1 | DU2 | true | 150 | 750 | Student, amount > $100, balance ≤ $1,000 → 0.5% | 0.75 |
| TC2 | DU1 | true | 200 | 1500 | Student, amount > $100, balance > $1,000 → 1% | 2.00 |
| TC3 | DU4 | true | 50 | 4200 | Student, amount ≤ $100, balance ≤ $5,000 → no fee | 0.00 |
| TC4 | DU3 | true | 10 | 10600 | Student, amount ≤ $100, balance > $5,000 → 0.5% | 0.05 |
| TC5 | DU6 | false | 700 | 4200 | Non-student, amount > $500, balance ≤ $5,000 → 0.5% | 3.50 |
| TC6 | DU5 | false | 1000 | 6000 | Non-student, amount > $500, balance > $5,000 → 1% | 10.00 |
| TC7 | DU7 | false | 250 | 17500 | Non-student, amount ≤ $500, balance > $10,000 → 0.5% | 1.25 |
| TC8 | DU8 | false | 400 | 8000 | Non-student, amount ≤ $500, balance ≤ $10,000 → no fee | 0.00 |

### 2.3 Transfer Test Cases (`FeesCalculatorTransferTest`)

#### Student Basis Paths

| Test ID | JUnit Method | Basis Path Covered | Inputs (`amount`, `fromBalance`, `toBalance`, `student`) | Spec Fee Rate | Expected Fee |
|---|---|---|---|---|---|
| **T-BP1** | `testTransferBasisPath1StudentLowAmountLowFromLowTo` | BP1 (`N1→N2→N3→N4→N16→N32`) | `50.0, 500.0, 500.0, true` | 0.1% (`0.001`) | `0.05` |
| **T-BP2** | `testTransferBasisPath2StudentLowAmountLowFromHighTo` | BP2 (`N1→N2→N3→N4→N17→N32`) | `50.0, 500.0, 1500.0, true` | 0.05% (`0.0005`) | `0.025` |
| **T-BP3** | `testTransferBasisPath3StudentLowAmountHighFromLowTo` | BP3 (`N1→N2→N3→N5→N18→N32`) | `50.0, 1500.0, 500.0, true` | 0.5% (`0.005`) | `0.25` |
| **T-BP4** | `testTransferBasisPath4StudentLowAmountHighFromHighTo` | BP4 (`N1→N2→N3→N5→N19→N32`) | `50.0, 1500.0, 1500.0, true` | 0.25% (`0.0025`) | `0.125` |
| **T-BP5** | `testTransferBasisPath5StudentHighAmountLowFromLowTo` | BP5 (`N1→N2→N6→N7→N20→N32`) | `200.0, 500.0, 500.0, true` | 0.05% (`0.0005`) | `0.10` |
| **T-BP6** | `testTransferBasisPath6StudentHighAmountLowFromHighTo` | BP6 (`N1→N2→N6→N7→N21→N32`) | `200.0, 500.0, 1500.0, true` | 0.025% (`0.00025`) | `0.05` |
| **T-BP7** | `testTransferBasisPath7StudentHighAmountHighFromLowTo` | BP7 (`N1→N2→N6→N8→N22→N32`) | `200.0, 1500.0, 500.0, true` | 0.25% (`0.0025`) | `0.50` |
| **T-BP8** | `testTransferBasisPath8StudentHighAmountHighFromHighTo` | BP8 (`N1→N2→N6→N8→N23→N32`) | `200.0, 1500.0, 1500.0, true` | 0.125% (`0.00125`) | `0.25` |

#### Non-Student Basis Paths

| Test ID | JUnit Method | Basis Path Covered | Inputs (`amount`, `fromBalance`, `toBalance`, `student`) | Spec Fee Rate | Expected Fee |
|---|---|---|---|---|---|
| **T-BP9** | `testTransferBasisPath9NonStudentLowAmountLowFromLowTo` | BP9 (`N1→N9→N10→N11→N24→N32`) | `50.0, 500.0, 500.0, false` | 0.2% (`0.002`) | `0.10` |
| **T-BP10** | `testTransferBasisPath10NonStudentLowAmountLowFromHighTo` | BP10 (`N1→N9→N10→N11→N25→N32`) | `50.0, 500.0, 1500.0, false` | 0.1% (`0.001`) | `0.05` |
| **T-BP11** | `testTransferBasisPath11NonStudentLowAmountHighFromLowTo` | BP11 (`N1→N9→N10→N12→N26→N32`) | `50.0, 1500.0, 500.0, false` | 1.0% (`0.01`) | `0.50` |
| **T-BP12** | `testTransferBasisPath12NonStudentLowAmountHighFromHighTo` | BP12 (`N1→N9→N10→N12→N27→N32`) | `50.0, 1500.0, 1500.0, false` | 0.5% (`0.005`) | `0.25` |
| **T-BP13** | `testTransferBasisPath13NonStudentHighAmountLowFromLowTo` | BP13 (`N1→N9→N13→N14→N28→N32`) | `200.0, 500.0, 500.0, false` | 0.1% (`0.001`) | `0.20` |
| **T-BP14** | `testTransferBasisPath14NonStudentHighAmountLowFromHighTo` | BP14 (`N1→N9→N13→N14→N29→N32`) | `200.0, 500.0, 1500.0, false` | 0.05% (`0.0005`) | `0.10` |
| **T-BP15** | `testTransferBasisPath15NonStudentHighAmountHighFromLowTo` | BP15 (`N1→N9→N13→N15→N30→N32`) | `200.0, 1500.0, 500.0, false` | 0.5% (`0.005`) | `1.00` |
| **T-BP16** | `testTransferBasisPath16NonStudentHighAmountHighFromHighTo` | BP16 (`N1→N9→N13→N15→N31→N32`) | `200.0, 1500.0, 1500.0, false` | 0.25% (`0.0025`) | `0.50` |

---

## 3. Test Results and Coverage

### 3.1 JaCoCo Coverage Summary

The combined local JaCoCo 0.8.11 report for `bank.utils.FeesCalculator` shows complete coverage of all three target methods and the constructor.

| Target | Instruction Coverage | Branch Coverage | Line Coverage | Complexity Covered | Methods Covered |
|---|---:|---:|---:|---:|---:|
| `calculateWithdrawalFee` | 100% | 100% (10/10) | 100% (11/11) | 6/6 (0 missed) | 1/1 |
| `calculateDepositInterest` | 100% | 100% (14/14) | 100% (17/17) | 8/8 (0 missed) | 1/1 |
| `calculateTransferFee` | 100% | 100% (30/30) | 100% (33/33) | 16/16 (0 missed) | 1/1 |
| `FeesCalculator()` | 100% | N/A | 100% (1/1) | 1/1 (0 missed) | 1/1 |
| **`FeesCalculator` overall** | **100% (205/205)** | **100% (54/54)** | **100% (62/62)** | **31/31 (0 missed)** | **4/4** |

The overall values include the constructor. Branch counts by operation follow from the control-flow analysis (five binary decisions including the short-circuit weekend condition for withdrawal, seven for deposit and fifteen for transfer) and agree with the measured class total of 54 branches.

The withdrawal slice contains 12 source-level elements, including the uninitialized declaration on line 8, and 11 executable lines. The declaration generates no executable bytecode. The isolated withdrawal run also achieved full method coverage. The deposit test set exercises all eight feasible DU-paths, and the transfer test set exercises all 16 basis paths. The complete combined report confirms 100% instruction, branch and line coverage for each target method. Coverage does not imply functional correctness: failing assertions still execute the target statements.

**Evidence provenance:** The numerical coverage figures above are taken from the supplied combined JaCoCo HTML report screenshot. GitHub Actions logs for the `dev` workflow on December 4, 2026 (commit `773d856fcf7ada304787fe7160193028cc77963b`) independently confirm that the JaCoCo report goal completed and analyzed 59 classes. Those logs do not print the method-level coverage percentages. The graded PR's CI coverage artifact or comment must therefore be checked against the measured local figures; the screenshot is not attributed to CI.

### 3.2 Test Execution Results

The combined local Maven run and the December 4 `dev` GitHub Actions run agree on the total test and failure counts. CI identifies the following test classes and outcomes:

| Operation / Test Class | Tests | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| Withdrawal — `WithdrawalSlicingTest` | 6 | 6 | 0 | 0 | 0 |
| Deposit — `FeesCalculatorDepositTest` | 8 | 7 | 1 | 0 | 0 |
| Transfer — `FeesCalculatorTransferTest` | 16 | 0 | 16 | 0 | 0 |
| **Assignment 2 test subtotal** | **30** | **13** | **17** | **0** | **0** |
| Existing `ATMTest` | 2 | 2 | 0 | 0 | 0 |
| Existing `FeesCalculatorTest` | 1 | 1 | 0 | 0 | 0 |
| **Complete repository suite** | **33** | **16** | **17** | **0** | **0** |

The local full-suite run completed on December 4, 2026 at 17:42:34 EST. The supplied GitHub Actions `dev` run completed the test execution at approximately 22:07:34 UTC (17:07:34 EST) on the same date. Both reported 33 tests, 17 failures, zero errors and zero skipped tests. The CI lint job reported zero Checkstyle violations and `BUILD SUCCESS`. The CI test job also reported `BUILD SUCCESS` after generating JaCoCo coverage because the informational test mode used `mvn -B -Dmaven.test.failure.ignore=true test`; this does not mean that every assertion passed.

The 17 assertion failures are intentional evidence of implementation defects, not test execution errors. All failing expected/actual pairs in the tables below agree with the supplied CI failure summary. Passing values are reported to the precision of the tests' assertion tolerances. Faults are localized in Section 4.

#### Withdrawal Results

The test cases were implemented using JUnit 5 in:

`src/test/java/bank/utils/WithdrawalSlicingTest.java`

Each test directly invokes `calculateWithdrawalFee()` and compares the returned fee against the expected value derived from the assignment specification.

| Test ID | JUnit Test Method | Expected Fee ($) | Actual Fee ($) | Result |
|---|---|---:|---:|---|
| W01 | `studentSaturdayWithdrawal` | 0.00 | 0.00 | Pass |
| W02 | `studentSundayWithdrawal` | 0.00 | 0.00 | Pass |
| W03 | `studentWeekdayWithdrawal` | 0.20 | 0.20 | Pass |
| W04 | `nonStudentLowBalanceWithdrawal` | 0.40 | 0.40 | Pass |
| W05 | `nonStudentMediumBalanceWithdrawal` | 0.20 | 0.20 | Pass |
| W06 | `nonStudentHighBalanceWithdrawal` | 0.00 | 0.00 | Pass |

Actual values matched the expected values within the specified floating-point tolerance.

The local Maven test execution reported six tests, zero failures, zero errors, and zero skipped tests. Checkstyle also completed successfully with zero violations.

#### Deposit Results

The eight parameterized cases were executed by `bank.utils.FeesCalculatorDepositTest`. CI identifies the failing case as `depositFee(...)[3]`, with the assertion at `FeesCalculatorDepositTest.java:23` (TC3).

| Test ID | Expected | Actual | Result |
|---|---|---|---|
| TC1 | 0.75 | 0.75 | Pass |
| TC2 | 2.00 | 2.00 | Pass |
| TC3 | 0.00 | 0.10 | **Fail** |
| TC4 | 0.05 | 0.05 | Pass |
| TC5 | 3.50 | 3.50 | Pass |
| TC6 | 10.00 | 10.00 | Pass |
| TC7 | 1.25 | 1.25 | Pass |
| TC8 | 0.00 | 0.00 | Pass |

#### Transfer Results

| Test ID | Expected Fee | Actual Fee | Result |
|---|---|---|---|
| **T-BP1** | `0.05` | `0.50` | **FAIL** |
| **T-BP2** | `0.025` | `0.25` | **FAIL** |
| **T-BP3** | `0.25` | `2.50` | **FAIL** |
| **T-BP4** | `0.125` | `1.25` | **FAIL** |
| **T-BP5** | `0.10` | `1.00` | **FAIL** |
| **T-BP6** | `0.05` | `0.50` | **FAIL** |
| **T-BP7** | `0.50` | `5.00` | **FAIL** |
| **T-BP8** | `0.25` | `2.50` | **FAIL** |
| **T-BP9** | `0.10` | `1.00` | **FAIL** |
| **T-BP10** | `0.05` | `0.50` | **FAIL** |
| **T-BP11** | `0.50` | `5.00` | **FAIL** |
| **T-BP12** | `0.25` | `2.50` | **FAIL** |
| **T-BP13** | `0.20` | `2.00` | **FAIL** |
| **T-BP14** | `0.10` | `1.00` | **FAIL** |
| **T-BP15** | `1.00` | `10.00` | **FAIL** |
| **T-BP16** | `0.50` | `11.00` | **FAIL** |

---

## 4. Fault Localization

All failing cases are grouped by the suspected fault or shared fault pattern. These are localized defects, not proposed changes to the production code.

| Fault ID | Failing Test Case(s) | Class & Method | Specific Condition / Statement | Justification |
|---|---|---|---|---|
| **F-D1** | `TC3` (DU4) | `bank.utils.FeesCalculator.calculateDepositInterest` | `interestPercentage = 0.002;` at line 50, when `student` is true, `amount <= 100` and `accountBalance <= 5000` | The specification requires no fee, but the assigned multiplier produces `50 × 0.002 = 0.10`, explaining the failure. |
| **F-T1** | `T-BP1`–`T-BP15` | `bank.utils.FeesCalculator.calculateTransferFee` | `feePercentage` assignments on lines 83, 85, 89, 91, 97, 99, 103, 105, 113, 115, 119, 121, 127, 129, and 133 | Each of the 15 tests returns exactly 10× the expected fee because each of the 15 `feePercentage` literals is one decimal place too high (the observed multiplier is 10 times the specified multiplier). |
| **F-T2** | `T-BP16` | `bank.utils.FeesCalculator.calculateTransferFee` | `feePercentage = 0.055;` on line 135 (`student == false`, `amount >= 100.00`, `fromAccountBalance >= 1000.00`, `toAccountBalance >= 1000.00`) | `T-BP16` returns `11.00` (5.5%) instead of the specified `0.50` (0.25%), exposing an incorrect constant (`0.055` instead of `0.0025`) that diverges even from the 10× shift pattern in the other branches. |

### Withdrawal Findings

No withdrawal faults were exposed by the six passing tests. The non-student balance of exactly $10,000 is not explicitly covered by the specification and was excluded rather than treated as an implementation fault. Complete line and branch coverage does not establish that a method is fault-free.

### Conclusion

All required structural analysis artifacts and their associated test cases are documented. The reported failures expose one deposit rate defect and two transfer fault patterns (15 incorrect multipliers and one separately incorrect multiplier). The failing assertions should remain in the `phase:tests` submission; no production code changes are required.

The JUnit tests belong under `src/test/java`, and the final report belongs at `docs/assignment2.md`.
