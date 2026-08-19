# Guía rápida de clase — Semana 2

## 1. Partimos por el problema

FreshMart recibe ventas desde varias sucursales y necesita consolidarlas rápido.

## 2. Mostramos el archivo de entrada

`src/main/resources/input/ventas_sucursales.csv`

Hay ventas correctas y ventas malas para demostrar manejo de errores.

## 3. Explicamos el Job

`freshMartVentasJob` es el proceso completo.

## 4. Explicamos el Step

`consolidarVentasStep` lee, procesa y consolida.

## 5. Explicamos chunks

`chunk(2)` significa que Spring Batch procesa de a dos registros por transacción.

## 6. Explicamos paralelismo

`ThreadPoolTaskExecutor` permite que varios chunks se procesen al mismo tiempo.

## 7. Explicamos errores

Ventas con cantidad cero, precio negativo o fecha mala se saltan con `SkipPolicy`.

## 8. Revisamos salidas

- `output/resumen_ventas.csv`
- `output/errores.csv`
