package com.nyarpee.economy;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class GoldFormat {

    private GoldFormat() {
    }

    public static String format(double value) {
        BigDecimal decimal = BigDecimal
                .valueOf(value)
                .setScale(3, RoundingMode.HALF_UP)
                .stripTrailingZeros();

        return decimal.toPlainString();
    }
}
