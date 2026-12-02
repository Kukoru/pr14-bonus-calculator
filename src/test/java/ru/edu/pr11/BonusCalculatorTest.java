package ru.edu.pr11;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class BonusCalculatorTest {
    private BonusCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new BonusCalculator();
    }

    // ГРАНИЧНЫЕ ПРОВЕРКИ (обязательное требование)

    @Test
    void kpiBoundaryExactly80UsesHigherRate() {
        EmployeePerformance p = new EmployeePerformance(100_000, 80.00, 3, 2);
        double bonus = calculator.calculate(p);
        // При KPI >= 80 базовая ставка 0.15
        assertEquals(100_000 * 0.15, bonus, 0.01);
    }

    @Test
    void kpiBoundaryJustBelow80UsesLowerRate() {
        EmployeePerformance p = new EmployeePerformance(100_000, 79.99, 3, 2);
        double bonus = calculator.calculate(p);
        // При KPI < 80 базовая ставка 0.05
        assertEquals(100_000 * 0.05, bonus, 0.01);
    }

    @Test
    void negativeSalaryThrowsException() {
        EmployeePerformance p = new EmployeePerformance(-1000, 85, 4, 3);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    @Test
    void negativeKpiThrowsException() {
        EmployeePerformance p = new EmployeePerformance(100_000, -5, 4, 3);
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(p));
    }

    // ОБЫЧНЫЕ ПРОВЕРКИ

    @Test
    void standardCalculationWithoutBonuses() {
        EmployeePerformance p = new EmployeePerformance(100_000, 70, 3, 3);
        // KPI < 80 -> ставка 0.05
        assertEquals(5_000, calculator.calculate(p), 0.01);
    }

    @Test
    void highKpiBaseRateApplied() {
        EmployeePerformance p = new EmployeePerformance(100_000, 85, 3, 3);
        // KPI >= 80 -> ставка 0.15
        assertEquals(15_000, calculator.calculate(p), 0.01);
    }

    @Test
    void ratingBonusAdded() {
        EmployeePerformance p = new EmployeePerformance(100_000, 70, 5, 3);
        // Базовая 0.05 + рейтинг бонус 0.05 = 0.10
        assertEquals(10_000, calculator.calculate(p), 0.01);
    }

    @Test
    void experienceBonusAdded() {
        EmployeePerformance p = new EmployeePerformance(100_000, 70, 3, 6);
        // Базовая 0.05 + стаж бонус 0.02 = 0.07
        assertEquals(7_000, calculator.calculate(p), 0.01);
    }

    @Test
    void variant8AdditionalCoefficientApplied() {
        EmployeePerformance p = new EmployeePerformance(100_000, 96, 5, 2); // KPI >= 95
        // Базовая ставка >=80 = 0.15
        // Рейтинг 5 = +0.05 -> итого 0.20
        // Вариант 8 доп. коэф. 45% -> 0.20 * 1.45 = 0.29
        assertEquals(29_000, calculator.calculate(p), 0.01);
    }

    // ПАРАМЕТРИЗОВАННЫЙ ТЕСТ (обязательное требование)

    @ParameterizedTest
    @CsvSource({
        "100000, 80, 3, 2, 15000",   // граница KPI включена в повышенный коэф.
        "100000, 79.99, 3, 2, 5000", // чуть ниже границы — базовый коэф.
        "100000, 95, 5, 10, 29000"   // вариант 8 срабатывает
    })
    void parameterizedCalculate(double salary, double kpi, int rating, int years, double expected) {
        EmployeePerformance p = new EmployeePerformance(salary, kpi, rating, years);
        assertEquals(expected, calculator.calculate(p), 0.01);
    }
}