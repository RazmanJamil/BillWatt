package com.example.electricitybill;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class BillCalculator {
    // Upper limit of each block (kWh) and its rate (sen/kWh)
    private static final int[] LIMIT = {200, 300, 600, 1000};
    private static final String[] RATE = {"21.8", "33.4", "51.6", "54.6"};
    private static final String[] LABEL = {"Block 1 (1-200 kWh)", "Block 2 (201-300 kWh)",
            "Block 3 (301-600 kWh)", "Block 4 (601-1000 kWh)"};

    // One line of the calculation: how many kWh fall in a block and what they cost
    public static class Block {
        public final String label;
        public final int kwh;
        public final String rate; // sen/kWh
        public final double charge; // RM

        Block(String label, int kwh, String rate, double charge) {
            this.label = label;
            this.kwh = kwh;
            this.rate = rate;
            this.charge = charge;
        }
    }

    public static List<Block> breakdown(int unit) {
        List<Block> list = new ArrayList<>();
        int previous = 0;
        for (int i = 0; i < LIMIT.length && unit > previous; i++) {
            int used = Math.min(unit, LIMIT[i]) - previous;
            BigDecimal sen = new BigDecimal(RATE[i]).multiply(BigDecimal.valueOf(used));
            list.add(new Block(LABEL[i], used, RATE[i], sen.movePointLeft(2).doubleValue()));
            previous = LIMIT[i];
        }
        return list;
    }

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

    public static double rebateAmount(double total, int rebate) {
        return BigDecimal.valueOf(total).multiply(BigDecimal.valueOf(rebate)).movePointLeft(2).doubleValue();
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
