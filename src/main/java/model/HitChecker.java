package model;


import java.math.BigDecimal;


public class HitChecker {
    public static boolean checkHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        BigDecimal halfR = r.divide(BigDecimal.valueOf(2));

        boolean circle = x.compareTo(BigDecimal.ZERO) >= 0 
            && y.compareTo(BigDecimal.ZERO) >= 0 
            && halfR.pow(2).compareTo(x.pow(2).add(y.pow(2))) >= 0;
        
        boolean triangle = x.compareTo(BigDecimal.ZERO) <= 0 
            && y.compareTo(BigDecimal.ZERO) >= 0 
            && y.compareTo(x.add(halfR)) <= 0;

        boolean rectangle = x.compareTo(BigDecimal.ZERO) >= 0 
            && y.compareTo(BigDecimal.ZERO) <= 0 
            && x.compareTo(halfR) <= 0 
            && y.compareTo(r.negate()) >= 0;

        return circle || triangle || rectangle;
    }
}
