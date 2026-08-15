package com.patrones.u1;

import java.util.List;

/**
 * Responsable únicamente de generar el reporte de órdenes.
 * Aplica SRP: su única razón para cambiar es una modificación en el
 * formato de presentación del reporte.
 */
public class OrderReporter {

    public void print(List<String> orders) {
        System.out.println("=== Reporte de Órdenes ===");
        orders.forEach(o -> System.out.println(" - " + o));
    }
}
