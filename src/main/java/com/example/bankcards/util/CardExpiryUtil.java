package com.example.bankcards.util;


import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;



public class CardExpiryUtil {

    private CardExpiryUtil() {}

    public static LocalDate defaultExpiryDate() {
        return LocalDate.now()
                .plusYears(3)
                .with(TemporalAdjusters.lastDayOfMonth());
    }
}
