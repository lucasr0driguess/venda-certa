package com.vendacerta.product.model;

public class DuplicateBarcodeException extends RuntimeException {

    public DuplicateBarcodeException(String barcode) {
        super("Já existe um produto com o código de barras " + barcode + ".");
    }
}
