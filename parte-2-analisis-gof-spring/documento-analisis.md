# Análisis de Patrones de Diseño GoF en Spring Framework

**Nombre:** Nicolás Andrés Palacio Boada
**Código:** 02240131003
**Curso:** Patrones de Diseño de Software
**Unidad:** Unidad 1 — Post-contenido, Parte 2
**Fecha:** 15 de agosto de 2026

---

## Introducción

Spring Framework es uno de los frameworks Java más usados en el desarrollo de aplicaciones empresariales, y también uno de los proyectos de código abierto más estudiados académicamente en relación con el uso de patrones de diseño (Ampatzoglou et al., 2015). Su código fuente, mantenido públicamente en GitHub, ofrece un caso de estudio real para verificar que los 23 patrones del catálogo del Gang of Four (Gamma et al., 1994) no son solo ejercicios de un libro de texto: son decisiones de diseño concretas que un framework maduro toma para resolver problemas reales de creación de objetos, composición de componentes y comunicación desacoplada.

El objetivo de este documento es identificar y analizar tres patrones GoF presentes en el código fuente de Spring Framework, uno de cada categoría (Creacional, Estructural y de Comportamiento), describiendo para cada uno la clase o interfaz concreta donde aparece, el problema de diseño específico que resuelve dentro de Spring, evidencia real de código que lo confirma, y el principio SOLID que ese patrón refuerza en ese contexto particular. Los tres patrones seleccionados —Singleton, Proxy y Observer— fueron localizados directamente en el repositorio oficial de Spring Framework en GitHub (spring-projects/spring-framework), y los fragmentos de código usados como evidencia se conservan, con su referencia de origen, en la carpeta `evidencia/` de este mismo repositorio.

---

## Análisis de Patrón 1: Singleton (Creacional)

**¿Cuál es el patrón y a qué categoría GoF pertenece?**
Singleton es un patrón Creacional cuyo propósito general es garantizar que una clase tenga una única instancia dentro de un ámbito determinado, y proveer un punto de acceso centralizado a esa instancia, evitando que distintas partes del sistema creen copias redundantes de un mismo objeto.

**¿Dónde aparece en Spring Framework?**
Aparece en `org.springframework.beans.factory.support.DefaultSingletonBeanRegistry`, ubicada en el módulo `spring-beans`. Esta clase es la base de la que heredan `AbstractBeanFactory` y, en última instancia, `DefaultListableBeanFactory`, el contenedor de IoC que administra todos los beans de una aplicación Spring. También se refleja en la anotación `@Scope("singleton")`, que es el alcance por defecto de cualquier bean declarado en el contenedor.

**¿Qué problema resuelve en este contexto?**
En una aplicación con cientos de beans (servicios, repositorios, controladores), instanciar una copia nueva de cada uno cada vez que se necesita sería costoso en memoria y, peor aún, rompería la coherencia del estado compartido: dos instancias distintas de un mismo `OrderRepository`, por ejemplo, no compartirían los mismos datos en memoria. Spring resuelve esto centralizando la creación y el almacenamiento de cada bean en un único mapa (`singletonObjects`), de modo que toda solicitud del mismo nombre de bean devuelve siempre la misma instancia. La alternativa directa —que cada clase cliente construya sus propias dependencias con `new`— multiplicaría instancias innecesarias y eliminaría cualquier posibilidad de gestionar el ciclo de vida de forma centralizada.

**¿Qué evidencia de código lo confirma?**
El fragmento guardado en `evidencia/01-singleton-DefaultSingletonBeanRegistry.java` muestra el mecanismo real: un `Map<String, Object>` (`singletonObjects`) actúa como caché única, y el método `addSingleton` usa `putIfAbsent` para garantizar, de forma atómica, que nunca se registre más de una instancia bajo el mismo nombre de bean; si ya existe una, lanza una excepción en lugar de sobrescribirla silenciosamente.

**¿Qué principio SOLID refuerza?**
Refuerza principalmente **SRP**: `DefaultSingletonBeanRegistry` tiene la única responsabilidad de administrar el ciclo de vida y la unicidad de las instancias ya creadas, una responsabilidad completamente separada de la lógica de creación de beans (que vive en `AbstractBeanFactory`) y de la resolución de dependencias (que vive en `DefaultListableBeanFactory`). Esta separación interna es la razón por la que Spring puede evolucionar el mecanismo de creación de beans sin tocar el registro de singletons, y viceversa.

---

## Análisis de Patrón 2: Proxy (Estructural)

**¿Cuál es el patrón y a qué categoría GoF pertenece?**
Proxy es un patrón Estructural cuyo propósito general es proporcionar un objeto sustituto o representante que controla el acceso a otro objeto, permitiendo insertar comportamiento adicional (control de acceso, registro, caché, transacciones) antes o después de delegar la llamada al objeto real, sin que el código cliente note la diferencia.

**¿Dónde aparece en Spring Framework?**
Aparece en `org.springframework.aop.framework.JdkDynamicAopProxy`, ubicada en el módulo `spring-aop`. Esta clase implementa `java.lang.reflect.InvocationHandler`, la interfaz estándar de Java para construir proxies dinámicos, y es la que Spring utiliza cuando el bean a interceptar implementa al menos una interfaz (para clases sin interfaz, Spring recurre a un proxy CGLIB en su lugar, pero el principio de diseño es el mismo).

**¿Qué problema resuelve en este contexto?**
Muchos comportamientos que un bean necesita —abrir y confirmar una transacción con `@Transactional`, verificar permisos, cachear el resultado de un método con `@Cacheable`— no tienen relación directa con la lógica de negocio del bean, pero deben ejecutarse alrededor de ella. Escribir ese código manualmente dentro de cada método de negocio duplicaría la misma lógica de infraestructura en decenas de clases y la mezclaría con reglas de negocio que no tienen nada que ver con transacciones o caché. Spring resuelve esto generando, en tiempo de ejecución, un proxy que intercepta la llamada al método, ejecuta el comportamiento transversal correspondiente, y solo entonces delega la llamada al objeto real. La alternativa sin Proxy obligaría a cada desarrollador a escribir manualmente ese código repetitivo en cada clase de servicio.

**¿Qué evidencia de código lo confirma?**
El fragmento en `evidencia/02-proxy-JdkDynamicAopProxy.java` muestra que la clase implementa `InvocationHandler` y expone un método `invoke(Object proxy, Method method, Object[] args)`, exactamente el mecanismo de intercepción de Java. El método `getProxy()` construye el proxy con `Proxy.newProxyInstance(...)`, pasando `this` como manejador de invocación: cada llamada a un método del bean pasa primero por `invoke()`, donde Spring ejecuta la cadena de *advices* configurados antes de invocar al objeto real.

**¿Qué principio SOLID refuerza?**
Refuerza **OCP** y, de forma secundaria, **SRP**. Refuerza OCP porque permite añadir comportamiento nuevo a un bean (una transacción, una política de caché) sin modificar ni una línea de su código fuente: el comportamiento se añade "por fuera", mediante un proxy configurado externamente. Refuerza SRP porque, gracias a este mecanismo, la clase de negocio conserva una única responsabilidad (su lógica de dominio), mientras que las responsabilidades transversales (transacciones, seguridad, caché) quedan encapsuladas en los *advices* que el proxy invoca.

---

## Análisis de Patrón 3: Observer (Comportamiento)

**¿Cuál es el patrón y a qué categoría GoF pertenece?**
Observer es un patrón de Comportamiento cuyo propósito general es definir una dependencia de uno-a-muchos entre objetos, de modo que cuando un objeto (el sujeto) cambia de estado, todos sus dependientes (los observadores) sean notificados automáticamente, sin que el sujeto necesite conocer las clases concretas de sus observadores.

**¿Dónde aparece en Spring Framework?**
Aparece en la interfaz `org.springframework.context.ApplicationListener<E extends ApplicationEvent>` y en su despachador, `org.springframework.context.event.SimpleApplicationEventMulticaster`, ambas en el módulo `spring-context`. `ApplicationContext` actúa como el sujeto observable, publicando eventos de tipo `ApplicationEvent` a través de `ApplicationEventPublisher`.

**¿Qué problema resuelve en este contexto?**
Cuando ocurre un evento relevante dentro de una aplicación —un usuario se registra, un pedido se confirma, el contexto de Spring termina de inicializarse— con frecuencia varios módulos distintos y no relacionados entre sí necesitan reaccionar a ese mismo evento (enviar un correo, registrar auditoría, invalidar una caché). Si el componente que genera el evento tuviera que invocar directamente a cada uno de esos módulos, quedaría acoplado a todos ellos, y agregar un nuevo interesado exigiría modificar el componente emisor cada vez. Spring resuelve esto con Observer: el emisor solo publica un evento a través de `ApplicationEventPublisher`, sin saber quién lo escucha, y `SimpleApplicationEventMulticaster` se encarga de recorrer la lista de listeners registrados y notificar a cada uno. La alternativa sin este patrón obligaría a un acoplamiento directo y creciente entre el emisor y cada nuevo interesado.

**¿Qué evidencia de código lo confirma?**
El fragmento en `evidencia/03-observer-ApplicationListener.java` muestra las dos mitades clásicas del patrón: la interfaz `ApplicationListener`, marcada con `@FunctionalInterface`, que declara el método `onApplicationEvent(E event)` que todo observador debe implementar; y `SimpleApplicationEventMulticaster.multicastEvent(...)`, que itera sobre `getApplicationListeners(event, type)` e invoca a cada listener registrado, sin conocer de antemano cuántos son ni qué clase concreta tiene cada uno.

**¿Qué principio SOLID refuerza?**
Refuerza principalmente **DIP** y, de forma directamente relacionada, **OCP**. Refuerza DIP porque tanto el emisor del evento como el multicaster dependen únicamente de la abstracción `ApplicationListener`, nunca de una implementación concreta de listener. Refuerza OCP porque agregar un nuevo interesado en un evento —una nueva clase que implemente `ApplicationListener`— no requiere modificar ni el emisor del evento ni el mecanismo de despacho: el sistema queda abierto a nuevos observadores sin cerrar ni tocar el código ya existente.

---

## Conclusiones

El análisis de estos tres patrones confirma que su presencia en Spring Framework no es casual ni decorativa: cada uno resuelve un problema de diseño concreto y verificable en el código fuente real del framework, y cada uno está directamente conectado con uno o más principios SOLID —Singleton con SRP, Proxy con OCP y SRP, y Observer con DIP y OCP—, lo que demuestra que los patrones GoF y los principios SOLID no son dos temas independientes, sino dos niveles de la misma disciplina de diseño: los principios son el criterio, y los patrones son una de las formas concretas de aplicarlo. La lección más importante para el diseño propio es que un patrón bien elegido no es una regla estética a seguir por convención, sino la respuesta a una pregunta muy específica —¿qué cambiaría si esto creciera, se extendiera o se reutilizara?— y que frameworks maduros como Spring toman esa pregunta en serio en prácticamente cada clase central de su arquitectura.

---

## Referencias

Ampatzoglou, A., Chatzigeorgiou, A., Charalampidou, S., & Avgeriou, P. (2015). The effect of GoF design patterns on stability: A case study. *IEEE Transactions on Software Engineering*, *41*(8), 781–802. https://doi.org/10.1109/TSE.2015.2414917

Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.

Spring Framework Documentation. (s. f.-a). AOP proxies. *Spring Framework Reference Documentation*. https://docs.spring.io/spring-framework/reference/core/aop/introduction-proxies.html

Spring Framework Documentation. (s. f.-b). ApplicationEventPublisher (Spring Framework 7.0.8 API) [Documentación Javadoc]. https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/context/ApplicationEventPublisher.html

Spring Framework Documentation. (s. f.-c). DefaultSingletonBeanRegistry (Spring Framework 7.0.8 API) [Documentación Javadoc]. https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/beans/factory/support/DefaultSingletonBeanRegistry.html
