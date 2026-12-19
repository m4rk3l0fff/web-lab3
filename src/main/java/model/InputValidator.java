package model;


import java.math.BigDecimal;


public class InputValidator {
    public static boolean isValidX(BigDecimal x) {
        return (x.compareTo(BigDecimal.valueOf(-3)) > 0 
            && x.compareTo(BigDecimal.valueOf(5)) < 0);
    }
    public static boolean isValidY(BigDecimal y) {
        return (y.stripTrailingZeros().scale() <= 0 
            && y.compareTo(BigDecimal.valueOf(-5)) >= 0 
            && y.compareTo(BigDecimal.valueOf(3)) <= 0);
    }
    public static boolean isValidGraphY(BigDecimal y) {
        return (y.compareTo(BigDecimal.valueOf(-5)) >= 0 
            && y.compareTo(BigDecimal.valueOf(3)) <= 0);
    }
    public static boolean isValidR(BigDecimal r) {
        BigDecimal[] numbers = {
            BigDecimal.valueOf(1),
            BigDecimal.valueOf(1.5),
            BigDecimal.valueOf(2),
            BigDecimal.valueOf(2.5),
            BigDecimal.valueOf(3)
        };

        for (BigDecimal number : numbers) {
            if (r.compareTo(number) == 0) {
                return true;
            }
        }

        return false;
    }
}
