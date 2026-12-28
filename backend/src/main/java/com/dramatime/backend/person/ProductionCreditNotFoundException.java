package com.dramatime.backend.person;

public class ProductionCreditNotFoundException extends RuntimeException {

    public ProductionCreditNotFoundException(String message) {
        super(message);
    }
}