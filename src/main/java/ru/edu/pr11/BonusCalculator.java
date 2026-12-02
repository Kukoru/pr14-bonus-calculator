package ru.edu.pr11;

public class BonusCalculator {
    // Вариант 8: дополнительный коэффициент модификатор 45%
    private static final double ADDITIONAL_COEFFICIENT = 0.45;

    public double calculate(EmployeePerformance p) {
        // Проверка некорректных отрицательных значений (обязательное правило)
        if (p.salary() < 0 || p.kpiPercent() < 0 || p.rating() < 0 || p.years() < 0) {
            throw new IllegalArgumentException("Отрицательные значения параметров недопустимы");
        }

        // Базовая ставка в зависимости от границы KPI 80.00
        double rate = p.kpiPercent() >= 80 ? 0.15 : 0.05; // граница включена в повышенный коэф.

        // Дополнительные коэффициенты из исходного кода
        if (p.rating() == 5) rate += 0.05;
        if (p.years() > 5) rate += 0.02;

        // Индивидуальная часть варианта 8: применяем доп. коэффициент 45%
        // Условие: высокий результат (KPI >= 95 ИЛИ рейтинг максимальный)
        if (p.kpiPercent() >= 95 || p.rating() == 5) {
            rate *= (1 + ADDITIONAL_COEFFICIENT); // увеличиваем ставку на 45%
        }

        return p.salary() * rate;
    }
}