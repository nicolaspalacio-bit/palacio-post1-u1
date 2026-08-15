package com.patrones.u1;

import java.util.ArrayList;
import java.util.List;

/**
 * Responsable únicamente de la persistencia de las órdenes.
 * Aplica SRP: su única razón para cambiar es una modificación en la
 * forma en la que se guardan o recuperan las órdenes (por ejemplo,
 * migrar de una lista en memoria a una base de datos real).
 */
public class OrderRepository {

    private final List<String> orders = new ArrayList<>();

    public void save(String orderId, double total) {
        orders.add(orderId + ":" + total);
        System.out.println("[DB] Orden guardada: " + orderId);
    }

    public List<String> findAll() {
        return List.copyOf(orders);
    }
}
