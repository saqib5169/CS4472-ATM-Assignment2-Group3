package bank.utils;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FeesCalculatorDepositTest {

    @ParameterizedTest(name = "{0}: student={1}, amount={2}, balance={3} -> {4}")
    @CsvSource({
        // TC,  student, amount, balance, expected   // DU pair
        "TC1, true,  150,  750,   0.75",   // DU2 44->70
        "TC2, true,  200,  1500,  2.00",   // DU1 42->70
        "TC3, true,  50,   4200,  0",   // DU1 50->70
        "TC4, true,  10,   10600, 0.05",   // DU3 48->70
        "TC5, false, 700,  4200,  3.50",   // DU6 58->70 
        "TC6, false, 1000, 6000,  10.00",  // DU5 56->70  
        "TC7, false, 250,  17500, 1.25",   // DU7 62->70  
        "TC8, false, 400,  8000,  0.00",   // DU8 64->70
    })
    void depositFee(String tc, boolean student, double amount, double balance, double expected) {
        FeesCalculator calc = new FeesCalculator();
        assertEquals(expected, calc.calculateDepositInterest(amount, balance, student), 0.001);
    }
}
