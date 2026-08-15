# Post-contenido — Unidad 1: Fundamentos de Patrones de Diseño y Buenas Prácticas

## Descripción

Repositorio del post-contenido de la Unidad 1 de Patrones de Diseño
de Software — Nicolás Andrés Palacio Boada, Universidad de Santander (UDES).
Contiene dos partes: refactorización SOLID de un God Object
(`parte-1-refactorizacion-solid/`) y análisis de patrones GoF en Spring
Framework (`parte-2-analisis-gof-spring/`).

## Parte 1 — Refactorización SOLID

Proyecto Maven que refactoriza `OrderProcessor` (una clase God Object que
mezclaba lógica de negocio, descuentos, persistencia, notificación y
presentación) aplicando SRP, OCP y DIP. Ver `parte-1-refactorizacion-solid/`.

### Cómo ejecutarlo

```bash
cd parte-1-refactorizacion-solid
mvn compile
mvn exec:java -Dexec.mainClass="com.patrones.u1.Main"
```

La clase `Main` procesa tres órdenes de ejemplo (cliente VIP, cliente
Regular y sin descuento) usando el sistema ya refactorizado, e imprime
el reporte final de órdenes guardadas en consola.

### Análisis de Violaciones SOLID

Violaciones identificadas en la clase original `OrderProcessor.java`
(conservada en el repositorio como evidencia del estado "antes"):

| Principio | Método/Sección afectada | Descripción de la violación |
|-----------|--------------------------|------------------------------|
| SRP | `calculateTotal` + `applyDiscount` + `saveOrder` + `sendEmail` + `printReport` | La clase concentra cinco responsabilidades sin relación entre sí (cálculo de impuestos, reglas de descuento, persistencia, notificación y presentación de reportes). Tiene, por lo tanto, cinco razones independientes para cambiar: una modificación en la tarifa de impuestos, en las reglas de descuento, en el mecanismo de almacenamiento, en el canal de notificación o en el formato del reporte obligaría a tocar la misma clase por motivos que no tienen nada que ver entre sí. |
| OCP | `applyDiscount` (if/else sobre `customerType`) | El método decide el porcentaje de descuento mediante una cadena de `if/else` que compara el `String customerType` contra valores fijos ("VIP", "REGULAR"). Agregar un nuevo tipo de cliente (por ejemplo, "PREMIUM") exige modificar el cuerpo de este método existente en lugar de extender el sistema agregando código nuevo, violando el principio de estar "abierto a extensión, cerrado a modificación". |
| DIP | Toda la clase (dependencias internas sin abstracciones) | `OrderProcessor` no depende de ninguna abstracción: la persistencia está resuelta directamente contra una `List<String>` en memoria y la notificación está resuelta directamente con `System.out.println`. Cualquier módulo de alto nivel que use `OrderProcessor` queda acoplado a estos detalles concretos de implementación; sustituir la persistencia en memoria por una base de datos real, o la consola por un servicio de correo real, exigiría modificar `OrderProcessor` mismo en lugar de inyectar una implementación distinta de una interfaz. |

### Refactorización aplicada

- **SRP** → se separaron las cinco responsabilidades en `TaxCalculator`,
  `OrderRepository`, `EmailNotifier` y `OrderReporter`, cada una con una
  única razón para cambiar.
- **OCP** → se extrajo la interfaz `DiscountStrategy` con las
  implementaciones `VipDiscount`, `RegularDiscount` y `NoDiscount`;
  agregar un nuevo tipo de descuento ya no requiere modificar código
  existente, solo agregar una clase nueva.
- **DIP** → `OrderService` depende únicamente de las abstracciones
  `TaxCalculator`, `OrderRepository`, `EmailNotifier` y
  `DiscountStrategy`, inyectadas por constructor, nunca de
  implementaciones concretas resueltas internamente.

## Parte 2 — Análisis de Patrones GoF en Spring

| # | Patrón | Categoría | Clase en Spring |
|---|--------|-----------|------------------|
| 1 | Singleton | Creacional | `org.springframework.beans.factory.support.DefaultSingletonBeanRegistry` |
| 2 | Proxy | Estructural | `org.springframework.aop.framework.JdkDynamicAopProxy` |
| 3 | Observer | Comportamiento | `org.springframework.context.ApplicationListener` / `SimpleApplicationEventMulticaster` |

Ver el análisis completo, con evidencia de código real y conexión a
principios SOLID, en `parte-2-analisis-gof-spring/documento-analisis.md`.
Los fragmentos de código fuente usados como evidencia están en
`parte-2-analisis-gof-spring/evidencia/`.

## Herramientas utilizadas

- Java 17 (JDK 21 usado para compilar y ejecutar), Apache Maven, VS Code, Git, GitHub
- Código fuente de Spring Framework (investigación): https://github.com/spring-projects/spring-framework

## Conclusiones

Refactorizar `OrderProcessor` mostró en la práctica algo que en teoría
suena abstracto: separar responsabilidades no es un ejercicio estético,
es lo que hace posible sustituir una pieza (por ejemplo, cambiar cómo se
guarda una orden) sin arriesgar romper las demás. Extraer
`DiscountStrategy` como interfaz demostró que OCP no elimina la
necesidad de decidir un algoritmo, solo mueve esa decisión fuera de la
clase que lo usa. Y encontrar Singleton, Proxy y Observer dentro del
código real de Spring —no como ejemplos de libro, sino como clases que
millones de aplicaciones usan todos los días— dejó claro que los
principios SOLID y los patrones GoF no son contenido de examen: son el
vocabulario que ya usa el software que se estudia y se usa a diario.
