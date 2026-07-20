package com.nttdata.bankproduct.exception;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String id) {
        super("Bank product not found with id: " + id);
    }
}
