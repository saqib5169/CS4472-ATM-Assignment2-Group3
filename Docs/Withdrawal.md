## Withdrawal – White-Box Testing Using Program Slicing

### 1. Analysis Process

**Testing target:** `bank.utils.FeesCalculator.calculateWithdrawalFee()`

**Testing technique:** Backward program slicing

**Slicing criterion:** `FinalUse(fee)` at line 30.

For the withdrawal operation, I used backward program slicing to identify the statements that influence the final value of `fee`. I started at the return statement on line 30 and worked backwards through the method, identifying both data and control dependencies.

The returned fee depends directly on the withdrawal amount and the `feePercentage` variable through the calculation on line 28. There are five possible assignments to `feePercentage`, depending on the customer's student status, the day of the transaction, and the account balance.

The conditional statements were included in the slice because they control which assignment to `feePercentage` is executed. Although these statements do not directly modify `fee`, they influence its final value.

The resulting slice contains all substantive statements in the withdrawal method.

#### Computed Slice

| ID | Line | Statement | Reason for Inclusion |
|---|---:|---|---|
| S1 | 8 | `double feePercentage;` | Declares the variable used to calculate the fee. |
| S2 | 10 | `if (student)` | Determines which fee calculation logic is executed. |
| S3 | 12 | Saturday or Sunday condition | Determines whether a student pays a withdrawal fee. |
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

### 2. Test Cases

Five mutually exclusive fee percentage assignments were identified in the computed slice. Therefore, at least five test cases are needed to execute every assignment.

I included a sixth test case to independently test Saturday and Sunday. This was done because the weekend condition uses a short-circuit OR operator. Testing only Saturday would leave one outcome of the Sunday comparison uncovered.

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

All 12 source-level slice elements are accounted for by the six test cases, achieving complete analytical slice coverage.

### 3. Test Results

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

### 4. Coverage Results

JaCoCo was used to verify that the implemented test cases achieved the intended coverage of the withdrawal method.

| Coverage Metric | Result |
|---|---|
| Analytical slice coverage | 12/12 elements (100%) |
| Instruction coverage | 100% |
| Branch coverage | 10/10 (100%) |
| Line coverage | 11/11 (100%) |
| Missed cyclomatic complexity | 0 out of 6 |
| Method coverage | 1/1 (100%) |
| Checkstyle violations | 0 |

The difference between the 12 source-level slice elements and the 11 executable lines reported by JaCoCo is due to the standalone declaration of `feePercentage`, which does not generate executable bytecode.

The coverage report confirms that every executable line and branch within the withdrawal method was exercised. Although only statement coverage of the computed slice was required, the test suite also achieved complete branch coverage.

These results were obtained from an isolated local execution of the withdrawal test suite and must be confirmed against the final PR's CI coverage report.

### 5. Fault Localization

| Fault ID | Class and Method | Exposing Test Cases | Description |
|---|---|---|---|
| N/A | `FeesCalculator.calculateWithdrawalFee()` | N/A | No faults were exposed by the six withdrawal test cases. |

All six withdrawal tests passed. The observed results were consistent with the explicitly defined withdrawal fee requirements.

One ambiguity was identified in the specification concerning non-student account balances of exactly $10,000. This was treated as a specification ambiguity rather than an implementation fault because no expected fee was explicitly defined for this value.

Although the tests achieved complete statement and branch coverage, these coverage results do not prove that the method is free of all possible faults.

No modifications were made to the production implementation.