# Post-contenido — Unidad 1: Fundamentos de Patrones de Diseño y Buenas Prácticas

## Descripción

Repositorio del post-contenido de la Unidad 1 de Patrones de Diseño
de Software — Nicolás Andrés Palacio Boada, Universidad de Santander (UDES).
Contiene dos partes: refactorización SOLID de un God Object
(`parte-1-refactorizacion-solid/`) y análisis de patrones GoF en Spring
Framework (`parte-2-analisis-gof-spring/`).

## Parte 1 — Refactorización SOLID

### Análisis de Violaciones SOLID

Violaciones identificadas en la clase original `OrderProcessor.java`
(conservada en el repositorio como evidencia del estado "antes"):

| Principio | Método/Sección afectada | Descripción de la violación |
|-----------|--------------------------|------------------------------|
| SRP | `calculateTotal` + `applyDiscount` + `saveOrder` + `sendEmail` + `printReport` | La clase concentra cinco responsabilidades sin relación entre sí (cálculo de impuestos, reglas de descuento, persistencia, notificación y presentación de reportes). Tiene, por lo tanto, cinco razones independientes para cambiar: una modificación en la tarifa de impuestos, en las reglas de descuento, en el mecanismo de almacenamiento, en el canal de notificación o en el formato del reporte obligaría a tocar la misma clase por motivos que no tienen nada que ver entre sí. |
| OCP | `applyDiscount` (if/else sobre `customerType`) | El método decide el porcentaje de descuento mediante una cadena de `if/else` que compara el `String customerType` contra valores fijos ("VIP", "REGULAR"). Agregar un nuevo tipo de cliente (por ejemplo, "PREMIUM") exige modificar el cuerpo de este método existente en lugar de extender el sistema agregando código nuevo, violando el principio de estar "abierto a extensión, cerrado a modificación". |
| DIP | Toda la clase (dependencias internas sin abstracciones) | `OrderProcessor` no depende de ninguna abstracción: la persistencia está resuelta directamente contra una `List<String>` en memoria y la notificación está resuelta directamente con `System.out.println`. Cualquier módulo de alto nivel que use `OrderProcessor` queda acoplado a estos detalles concretos de implementación; sustituir la persistencia en memoria por una base de datos real, o la consola por un servicio de correo real, exigiría modificar `OrderProcessor` mismo en lugar de inyectar una implementación distinta de una interfaz. |
