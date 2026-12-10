package com.example.electricitybill;

public class Bill {
    public static final String[] MONTHS = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    long id;
    int month;   // 0 = January
    int unit;
    int rebate;
    double total;
    double finalCost;

    @Override
    public String toString() { // text shown in the ListView
        return MONTHS[month] + "  -  " + BillCalculator.money(finalCost);
    }
}
