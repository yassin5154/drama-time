package com.dramatime.backend.production;

public class ProductionNotFoundException extends RuntimeException {

    public ProductionNotFoundException(String message) {
        super(message);
    }
}