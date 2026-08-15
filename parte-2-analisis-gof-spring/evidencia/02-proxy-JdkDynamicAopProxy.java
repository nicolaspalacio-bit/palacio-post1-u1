// Fuente: org.springframework.aop.framework.JdkDynamicAopProxy
// Modulo: spring-aop
// Repositorio: https://github.com/spring-projects/spring-framework/blob/main/spring-aop/src/main/java/org/springframework/aop/framework/JdkDynamicAopProxy.java
// Licencia: Apache License 2.0
// Fragmento reproducido con fines academicos (evidencia de patron Proxy).

// La clase implementa InvocationHandler: es el mecanismo estandar de Java
// para construir un proxy dinamico que intercepta TODAS las llamadas
// a metodos de las interfaces implementadas por el bean original.
final class JdkDynamicAopProxy implements AopProxy, InvocationHandler, Serializable {

    private final AdvisedSupport advised;

    @Override
    public Object getProxy(ClassLoader classLoader) {
        // Crea el proxy dinamico usando las interfaces del bean real
        return Proxy.newProxyInstance(classLoader, this.proxiedInterfaces, this);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // Punto central de intercepcion: aqui se ejecutan los "advices"
        // (p. ej. @Transactional, @Cacheable) antes/despues de invocar
        // el metodo real del objeto de negocio (target).
        // ... cadena de interceptores (MethodInterceptor) ...
        return null; // simplificado para fines de evidencia
    }
}
