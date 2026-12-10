package com.example.electricitybill;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BillCalculator {
    // Upper limit of each block (kWh) and its rate (sen/kWh)
    private static final int[] LIMIT = {200, 300, 600, 1000};
    private static final String[] RATE = {"21.8", "33.4", "51.6", "54.6"};

    public static double totalCharges(int unit) {
        BigDecimal sen = BigDecimal.ZERO;
        int previous = 0;
        for (int i = 0; i < LIMIT.length && unit > previous; i++) {
            int used = Math.min(unit, LIMIT[i]) - previous;
            sen = sen.add(new BigDecimal(RATE[i]).multiply(BigDecimal.valueOf(used)));
            previous = LIMIT[i];
        }
        return sen.movePointLeft(2).doubleValue(); // sen to RM
    }

    public static double finalCost(double total, int rebate) {
        return BigDecimal.valueOf(total)
                .multiply(BigDecimal.valueOf(100 - rebate))
                .movePointLeft(2).doubleValue();
    }

    public static String money(double value) {
        return "RM " + BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
