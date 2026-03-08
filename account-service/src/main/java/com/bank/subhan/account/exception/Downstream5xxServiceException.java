package com.bank.subhan.account.exception;

public class Downstream5xxServiceException extends RuntimeException {
    private int statusCode;

    public Downstream5xxServiceException(String message) {
        super(message);
    }

    public Downstream5xxServiceException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
