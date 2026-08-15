package com.patrones.u1;

import java.util.List;

/**
 * Orquesta el proceso de una orden dependiendo únicamente de
 * abstracciones (TaxCalculator, OrderRepository, EmailNotifier,
 * DiscountStrategy), nunca de implementaciones concretas.
 *
 * Aplica DIP: los módulos de alto nivel (esta clase) no dependen de
 * detalles de bajo nivel; ambos dependen de abstracciones inyectadas
 * por constructor. Esto también facilita las pruebas unitarias, ya
 * que cada colaborador puede sustituirse por un doble de prueba.
 */
public class OrderService {

    private final TaxCalculator taxCalculator;
    private final OrderRepository repository;
    private final EmailNotifier notifier;
    private final DiscountStrategy discountStrategy;

    // Inyección por constructor — DIP aplicado
    public OrderService(TaxCalculator taxCalculator,
                         OrderRepository repository,
                         EmailNotifier notifier,
                         DiscountStrategy discountStrategy) {
        this.taxCalculator = taxCalculator;
        this.repository = repository;
        this.notifier = notifier;
        this.discountStrategy = discountStrategy;
    }

    public void processOrder(String orderId, String email, List<Double> prices) {
        double total = taxCalculator.calculateTotal(prices);
        double discounted = discountStrategy.apply(total);
        repository.save(orderId, discounted);
        notifier.sendConfirmation(email, orderId);
    }
}
