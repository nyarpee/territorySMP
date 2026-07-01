package com.nyarpee.economy;

public class GoldTransactionResult {

    private final boolean success;
    private final String message;

    private GoldTransactionResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static GoldTransactionResult success(String message) {
        return new GoldTransactionResult(true, message);
    }

    public static GoldTransactionResult failure(String message) {
        return new GoldTransactionResult(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}