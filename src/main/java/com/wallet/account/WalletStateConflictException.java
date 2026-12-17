package com.wallet.account;

public class WalletStateConflictException extends RuntimeException {

    public WalletStateConflictException(String message) {
        super(message);
    }
}