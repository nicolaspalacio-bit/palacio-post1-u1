// Fuente: org.springframework.context.ApplicationListener
//         org.springframework.context.event.SimpleApplicationEventMulticaster
// Modulo: spring-context
// Repositorio:
//   https://github.com/spring-projects/spring-framework/blob/main/spring-context/src/main/java/org/springframework/context/ApplicationListener.java
//   https://github.com/spring-projects/spring-framework/blob/main/spring-context/src/main/java/org/springframework/context/event/SimpleApplicationEventMulticaster.java
// Licencia: Apache License 2.0
// Fragmento reproducido con fines academicos (evidencia de patron Observer).

// (1) La abstraccion que todo "observador" debe implementar:
@FunctionalInterface
public interface ApplicationListener<E extends ApplicationEvent> extends EventListener {
    // Handle an application event.
    void onApplicationEvent(E event);
}

// (2) El "sujeto" que notifica a todos los observadores registrados,
//     sin conocer sus clases concretas:
public class SimpleApplicationEventMulticaster extends AbstractApplicationEventMulticaster {

    public void multicastEvent(ApplicationEvent event, ResolvableType eventType) {
        ResolvableType type = (eventType != null ? eventType : ResolvableType.forInstance(event));
        Executor executor = getTaskExecutor();
        for (ApplicationListener<?> listener : getApplicationListeners(event, type)) {
            if (executor != null) {
                executor.execute(() -> invokeListener(listener, event));
            } else {
                invokeListener(listener, event);
            }
        }
    }
}
