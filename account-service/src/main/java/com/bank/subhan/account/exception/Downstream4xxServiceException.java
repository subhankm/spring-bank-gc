package com.bank.subhan.account.exception;

public class Downstream4xxServiceException extends RuntimeException {
    private int statusCode;

    public Downstream4xxServiceException(String message) {
        super(message);
    }

    public Downstream4xxServiceException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
