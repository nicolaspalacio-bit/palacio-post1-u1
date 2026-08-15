// Fuente: org.springframework.beans.factory.support.DefaultSingletonBeanRegistry
// Modulo: spring-beans
// Repositorio: https://github.com/spring-projects/spring-framework/blob/main/spring-beans/src/main/java/org/springframework/beans/factory/support/DefaultSingletonBeanRegistry.java
// Licencia: Apache License 2.0
// Fragmento reproducido con fines academicos (evidencia de patron Singleton).

public class DefaultSingletonBeanRegistry extends SimpleAliasRegistry
        implements SingletonBeanRegistry {

    // Cache central: un unico mapa contiene la unica instancia de cada bean
    private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>(256);

    @Override
    public void registerSingleton(String beanName, Object singletonObject) {
        this.singletonLock.lock();
        try {
            addSingleton(beanName, singletonObject);
        } finally {
            this.singletonLock.unlock();
        }
    }

    protected void addSingleton(String beanName, Object singletonObject) {
        // putIfAbsent garantiza que solo exista una instancia por nombre de bean
        Object oldObject = this.singletonObjects.putIfAbsent(beanName, singletonObject);
        if (oldObject != null) {
            throw new IllegalStateException("Could not register object [" + singletonObject +
                    "] under bean name '" + beanName + "': there is already object [" + oldObject + "] bound");
        }
        this.registeredSingletons.add(beanName);
    }
}
