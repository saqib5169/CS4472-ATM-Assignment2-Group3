## Deposit — `FeesCalculator.calculateDepositInterest`

### 1. Process and assumptions (DU-path analysis)

To approach the `interestPercentage` variable, I analyzed the function it was called within, `calculateDepositInterest`. I started by checking where the variable was defined and where it was used. From there I built a control flow graph to map everything out from lines 33–73. I marked decisions at nodes 37, 39, 41, 47, 54, 55 and 61, which led to V(G) being 8. The variable was defined at nodes 42, 44, 48, 50, 56, 58, 62 and 64, with one c-use at node 70. There is no other definition between any definition node and node 70, so every DU-path is def-clear, and all of the paths collapse at node 70. Because there is only one use, All-Defs, All-Uses and All-DU-Paths require the same 8 test cases. I chose one set of test inputs per DU-path to force each branch to execute, and compared the expected values from the specification to the actual values returned.

The assumptions I made were that the fee is the value the method returns, amounts and balances are always non-negative, the thresholds are strict (`>`), and doubles are compared with a tolerance of 0.001. The boundary values (100, 1000, 5000, 500 and 10000) are not required for DU coverage, so I checked them by inspecting the code instead; all of them use strict `>` like the specification.

### 2. DU-path table

| DU-path | Def node | Use node | Path | Def-clear | Feasible |
|---|---|---|---|---|---|
| DU1 | 42 | 70 | 35→37→39→41→42→70 | Y | Y |
| DU2 | 44 | 70 | 35→37→39→41→44→70 | Y | Y |
| DU3 | 48 | 70 | 35→37→39→47→48→70 | Y | Y |
| DU4 | 50 | 70 | 35→37→39→47→50→70 | Y | Y |
| DU5 | 56 | 70 | 35→37→54→55→56→70 | Y | Y |
| DU6 | 58 | 70 | 35→37→54→55→58→70 | Y | Y |
| DU7 | 62 | 70 | 35→37→54→61→62→70 | Y | Y |
| DU8 | 64 | 70 | 35→37→54→61→64→70 | Y | Y |

### 3. Test cases

| TC | DU-path | Student | Amount | Balance | Spec clause | Expected fee |
|---|---|---|---|---|---|---|
| TC1 | DU2 | true | 150 | 750 | Student, amount > $100, balance ≤ $1,000 → 0.5% | 0.75 |
| TC2 | DU1 | true | 200 | 1500 | Student, amount > $100, balance > $1,000 → 1% | 2.00 |
| TC3 | DU4 | true | 50 | 4200 | Student, amount ≤ $100, balance ≤ $5,000 → no fee | 0.00 |
| TC4 | DU3 | true | 10 | 10600 | Student, amount ≤ $100, balance > $5,000 → 0.5% | 0.05 |
| TC5 | DU6 | false | 700 | 4200 | Non-student, amount > $500, balance ≤ $5,000 → 0.5% | 3.50 |
| TC6 | DU5 | false | 1000 | 6000 | Non-student, amount > $500, balance > $5,000 → 1% | 10.00 |
| TC7 | DU7 | false | 250 | 17500 | Non-student, amount ≤ $500, balance > $10,000 → 0.5% | 1.25 |
| TC8 | DU8 | false | 400 | 8000 | Non-student, amount ≤ $500, balance ≤ $10,000 → no fee | 0.00 |

### 4. Results

| TC | Expected | Actual | Result |
|---|---|---|---|
| TC1 | 0.75 | 0.75 | Pass |
| TC2 | 2.00 | 2.00 | Pass |
| TC3 | 0.00 | 0.10 | **Fail** |
| TC4 | 0.05 | 0.05 | Pass |
| TC5 | 3.50 | 3.50 | Pass |
| TC6 | 10.00 | 10.00 | Pass |
| TC7 | 1.25 | 1.25 | Pass |
| TC8 | 0.00 | 0.00 | Pass |
