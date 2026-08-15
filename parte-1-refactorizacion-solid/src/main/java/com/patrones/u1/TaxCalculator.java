package com.patrones.u1;

import java.util.List;

/**
 * Responsable únicamente de calcular el total de una orden con impuestos.
 * Aplica SRP: su única razón para cambiar es una modificación en la
 * forma de calcular impuestos (por ejemplo, un cambio en la tarifa o
 * en la fórmula de cálculo).
 */
public class TaxCalculator {

    private final double taxRate;

    public TaxCalculator(double taxRate) {
        this.taxRate = taxRate;
    }

    public double calculateTotal(List<Double> prices) {
        double subtotal = prices.stream().mapToDouble(Double::doubleValue).sum();
        return subtotal + (subtotal * taxRate);
    }
}
