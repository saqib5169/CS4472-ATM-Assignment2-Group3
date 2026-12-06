package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FeesCalculatorTransferTest {

    private static final double DELTA = 1e-6;
    private FeesCalculator calculator;

    @BeforeEach
    public void setUp() {
        calculator = new FeesCalculator();
    }

    @Test
    public void testTransferBasisPath1StudentLowAmountLowFromLowTo() {
        // BP1: N1 -> N2 -> N3 -> N4 -> N16 -> N32 (Spec: 0.1% of 50.0 = 0.05)
        double fee = calculator.calculateTransferFee(50.0, 500.0, 500.0, true);
        assertEquals(0.05, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath2StudentLowAmountLowFromHighTo() {
        // BP2: N1 -> N2 -> N3 -> N4 -> N17 -> N32 (Spec: 0.05% of 50.0 = 0.025)
        double fee = calculator.calculateTransferFee(50.0, 500.0, 1500.0, true);
        assertEquals(0.025, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath3StudentLowAmountHighFromLowTo() {
        // BP3: N1 -> N2 -> N3 -> N5 -> N18 -> N32 (Spec: 0.5% of 50.0 = 0.25)
        double fee = calculator.calculateTransferFee(50.0, 1500.0, 500.0, true);
        assertEquals(0.25, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath4StudentLowAmountHighFromHighTo() {
        // BP4: N1 -> N2 -> N3 -> N5 -> N19 -> N32 (Spec: 0.25% of 50.0 = 0.125)
        double fee = calculator.calculateTransferFee(50.0, 1500.0, 1500.0, true);
        assertEquals(0.125, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath5StudentHighAmountLowFromLowTo() {
        // BP5: N1 -> N2 -> N6 -> N7 -> N20 -> N32 (Spec: 0.05% of 200.0 = 0.10)
        double fee = calculator.calculateTransferFee(200.0, 500.0, 500.0, true);
        assertEquals(0.10, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath6StudentHighAmountLowFromHighTo() {
        // BP6: N1 -> N2 -> N6 -> N7 -> N21 -> N32 (Spec: 0.025% of 200.0 = 0.05)
        double fee = calculator.calculateTransferFee(200.0, 500.0, 1500.0, true);
        assertEquals(0.05, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath7StudentHighAmountHighFromLowTo() {
        // BP7: N1 -> N2 -> N6 -> N8 -> N22 -> N32 (Spec: 0.25% of 200.0 = 0.50)
        double fee = calculator.calculateTransferFee(200.0, 1500.0, 500.0, true);
        assertEquals(0.50, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath8StudentHighAmountHighFromHighTo() {
        // BP8: N1 -> N2 -> N6 -> N8 -> N23 -> N32 (Spec: 0.125% of 200.0 = 0.25)
        double fee = calculator.calculateTransferFee(200.0, 1500.0, 1500.0, true);
        assertEquals(0.25, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath9NonStudentLowAmountLowFromLowTo() {
        // BP9: N1 -> N9 -> N10 -> N11 -> N24 -> N32 (Spec: 0.2% of 50.0 = 0.10)
        double fee = calculator.calculateTransferFee(50.0, 500.0, 500.0, false);
        assertEquals(0.10, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath10NonStudentLowAmountLowFromHighTo() {
        // BP10: N1 -> N9 -> N10 -> N11 -> N25 -> N32 (Spec: 0.1% of 50.0 = 0.05)
        double fee = calculator.calculateTransferFee(50.0, 500.0, 1500.0, false);
        assertEquals(0.05, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath11NonStudentLowAmountHighFromLowTo() {
        // BP11: N1 -> N9 -> N10 -> N12 -> N26 -> N32 (Spec: 1.0% of 50.0 = 0.50)
        double fee = calculator.calculateTransferFee(50.0, 1500.0, 500.0, false);
        assertEquals(0.50, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath12NonStudentLowAmountHighFromHighTo() {
        // BP12: N1 -> N9 -> N10 -> N12 -> N27 -> N32 (Spec: 0.5% of 50.0 = 0.25)
        double fee = calculator.calculateTransferFee(50.0, 1500.0, 1500.0, false);
        assertEquals(0.25, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath13NonStudentHighAmountLowFromLowTo() {
        // BP13: N1 -> N9 -> N13 -> N14 -> N28 -> N32 (Spec: 0.1% of 200.0 = 0.20)
        double fee = calculator.calculateTransferFee(200.0, 500.0, 500.0, false);
        assertEquals(0.20, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath14NonStudentHighAmountLowFromHighTo() {
        // BP14: N1 -> N9 -> N13 -> N14 -> N29 -> N32 (Spec: 0.05% of 200.0 = 0.10)
        double fee = calculator.calculateTransferFee(200.0, 500.0, 1500.0, false);
        assertEquals(0.10, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath15NonStudentHighAmountHighFromLowTo() {
        // BP15: N1 -> N9 -> N13 -> N15 -> N30 -> N32 (Spec: 0.5% of 200.0 = 1.00)
        double fee = calculator.calculateTransferFee(200.0, 1500.0, 500.0, false);
        assertEquals(1.00, fee, DELTA);
    }

    @Test
    public void testTransferBasisPath16NonStudentHighAmountHighFromHighTo() {
        // BP16: N1 -> N9 -> N13 -> N15 -> N31 -> N32 (Spec: 0.25% of 200.0 = 0.50)
        double fee = calculator.calculateTransferFee(200.0, 1500.0, 1500.0, false);
        assertEquals(0.50, fee, DELTA);
    }
}
