package com.patrones.u1;

/**
 * Abstracción que representa un algoritmo de descuento.
 * Aplica OCP: el sistema queda abierto a nuevos tipos de descuento
 * (agregar una clase nueva) y cerrado a modificación (no hay que
 * tocar el código existente para incorporar una nueva estrategia).
 */
public interface DiscountStrategy {
    double apply(double total);
}
