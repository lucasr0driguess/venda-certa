package com.vendacerta.sales.model;
public class SaleNotFoundException extends RuntimeException {
    public SaleNotFoundException(Long id) { super("Venda não encontrada: " + id + "."); }
}
