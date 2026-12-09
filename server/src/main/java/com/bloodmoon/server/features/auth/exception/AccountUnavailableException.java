package com.bloodmoon.server.features.auth.exception;

public class AccountUnavailableException extends RuntimeException {
    public AccountUnavailableException() {
        super("Unable to authenticate with provided credentials");
    }
}
