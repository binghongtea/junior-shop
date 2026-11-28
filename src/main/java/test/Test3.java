package test;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Test3 {
    public static void main(String[] args) {
        BigDecimal price = new BigDecimal("29.90");
        int number = 3;
        double discount = 0.9;
        BigDecimal total = price.multiply(BigDecimal.valueOf(number))
                .multiply(BigDecimal.valueOf(discount))
                .setScale(2, RoundingMode.HALF_UP);
        System.out.println(total);
        Double a = 2.0;
        Double b = 2.00;
        System.out.println(a == b);
        System.out.println(a.equals(b));
        System.out.println(a.compareTo(b));
    }
}
