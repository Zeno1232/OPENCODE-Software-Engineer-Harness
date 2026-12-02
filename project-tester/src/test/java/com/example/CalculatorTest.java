package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class CalculatorTest {

    @Test
    void testAddition() {
        assertEquals(7, Calculator.addition(4, 3));
        assertEquals(0, Calculator.addition(-1, 1));
    }

    @Test
    void testSubstraction() {
        assertEquals(1, Calculator.subtraction(4, 3));
        assertEquals(-2, Calculator.subtraction(-1, 1));
    }

    @Test
    void testMultiplication() {
        assertEquals(12, Calculator.multiplication(4, 3));
        assertEquals(-1, Calculator.multiplication(-1, 1));
    }

    @Test
    void testDivision() {
        assertEquals(4, Calculator.division(12, 3));
        assertEquals(1, Calculator.division(1, 1));
    }
}