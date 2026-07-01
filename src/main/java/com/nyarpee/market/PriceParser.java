package com.nyarpee.market;

public class PriceParser {

    private PriceParser() {
    }

    public static double parse(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Price is empty.");
        }

        String text = input.trim().toLowerCase();

        if (text.isEmpty()) {
            throw new IllegalArgumentException("Price is empty.");
        }

        double multiplier = 1.0;

        if (text.endsWith("k")) {
            multiplier = 1_000.0;
            text = text.substring(0, text.length() - 1);
        } else if (text.endsWith("m")) {
            multiplier = 1_000_000.0;
            text = text.substring(0, text.length() - 1);
        } else if (text.endsWith("b")) {
            multiplier = 1_000_000_000.0;
            text = text.substring(0, text.length() - 1);
        }

        double base;

        try {
            base = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid price.");
        }

        double result = base * multiplier;

        if (result <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0.");
        }

        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Price is too large.");
        }

        return result;
    }
}
