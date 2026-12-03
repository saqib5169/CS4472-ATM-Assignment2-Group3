# Assignment 2: White-Box Testing Report


## 1. Process, Analysis Artifacts, and Assumptions

### 1.1 Withdrawal — Program Slicing (`calculateWithdrawalFee`)

---

### 1.2 Deposit — Data-Flow / DU-Path Testing (`calculateDepositInterest`)

---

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

---

### 2.2 Deposit Test Cases


---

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

### 3.1 JaCoCo Coverage Summary (from CI)

| Target | Line / Instruction Coverage | Branch Coverage | Line Coverage | Complexity Covered |
|---|---|---|---|---|
| `bank.utils.FeesCalculator` (overall) | *TBD%* | *TBD%* |  | |
| `calculateWithdrawalFee` | *TBD%* | *TBD%* | | |
| `calculateDepositInterest` | *TBD%* | *TBD%* | | |
| `calculateTransferFee` | **100%** | **100%** | **100% (33/33)** | **16/16 (0 missed)** |

### 3.2 Test Execution Results

#### Withdrawal Results

#### Deposit Results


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

| Fault ID | Failing Test Case(s) | Class & Method | Specific Condition / Statement | Justification |
|---|---|---|---|---|
| **F-W1**  |  | `bank.utils.FeesCalculator.calculateWithdrawalFee` | |  |
| **F-D1**  | | `bank.utils.FeesCalculator.calculateDepositInterest` |  |  |
| **F-T1** | `T-BP1`–`T-BP15` | `bank.utils.FeesCalculator.calculateTransferFee` | `feePercentage` assignments on lines 83, 85, 89, 91, 97, 99, 103, 105, 113, 115, 119, 121, 127, 129, and 133 | Each of the 15 tests returns exactly 10× the expected fee because every `feePercentage` literal is shifted one decimal place too high (divided by 10 instead of 100 when converting percentages to decimal multipliers). |
| **F-T2** | `T-BP16` | `bank.utils.FeesCalculator.calculateTransferFee` | `feePercentage = 0.055;` on line 135 (`student == false`, `amount >= 100.00`, `fromAccountBalance >= 1000.00`, `toAccountBalance >= 1000.00`) | `T-BP16` returns `11.00` (5.5%) instead of the specified `0.50` (0.25%), exposing an incorrect constant (`0.055` instead of `0.0025`) that diverges even from the 10× shift pattern in the other branches. |