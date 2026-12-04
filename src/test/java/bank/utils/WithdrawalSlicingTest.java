
package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Calendar;

import org.junit.jupiter.api.Test;

class WithdrawalSlicingTest {

    private final FeesCalculator calculator = new FeesCalculator();
    private static final double DELTA = 0.000001;

    // W01: Covers S4 through the Saturday condition.
    // Specification: Student weekend withdrawals have no fee.
    @Test
    void studentSaturdayWithdrawal() {
        double fee = calculator.calculateWithdrawalFee(
                200.0, 5000.0, true, Calendar.SATURDAY);

        assertEquals(0.0, fee, DELTA);
    }

    // W02: Covers S4 through the Sunday condition.
    // Specification: Student weekend withdrawals have no fee.
    @Test
    void studentSundayWithdrawal() {
        double fee = calculator.calculateWithdrawalFee(
                200.0, 5000.0, true, Calendar.SUNDAY);

        assertEquals(0.0, fee, DELTA);
    }

    // W03: Covers S5 when both weekend conditions are false.
    // Specification: Student weekday withdrawals have a 0.1% fee.
    @Test
    void studentWeekdayWithdrawal() {
        double fee = calculator.calculateWithdrawalFee(
                200.0, 5000.0, true, Calendar.MONDAY);

        assertEquals(0.20, fee, DELTA);
    }

    // W04: Covers S7 when the balance is below $1000.
    // Specification: Non-student low balances have a 0.2% fee.
    @Test
    void nonStudentLowBalanceWithdrawal() {
        double fee = calculator.calculateWithdrawalFee(
                200.0, 500.0, false, Calendar.MONDAY);

        assertEquals(0.40, fee, DELTA);
    }

    // W05: Covers S9 when the balance is at least $1000
    // but less than $10000.
    // Specification: Non-student medium balances have a 0.1% fee.
    @Test
    void nonStudentMediumBalanceWithdrawal() {
        double fee = calculator.calculateWithdrawalFee(
                200.0, 1000.0, false, Calendar.MONDAY);

        assertEquals(0.20, fee, DELTA);
    }

    // W06: Covers S10 when the balance is above $10000.
    // Specification: Non-student high balances have no fee.
    @Test
    void nonStudentHighBalanceWithdrawal() {
        double fee = calculator.calculateWithdrawalFee(
                200.0, 15000.0, false, Calendar.MONDAY);

        assertEquals(0.0, fee, DELTA);
    }
}
