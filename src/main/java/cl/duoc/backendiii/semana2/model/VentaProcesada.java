package cl.duoc.backendiii.semana2.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo de salida del processor.
 *
 * A) Aquí los datos ya vienen limpios y convertidos.
 * B) La cantidad ya es número, el precio es BigDecimal y la fecha es LocalDate.
 * C) Además agregamos totalVenta y rotacion para apoyar el informe final.
 */
public record VentaProcesada(
        String idVenta,
        String sucursal,
        String producto,
        String categoria,
        int cantidad,
        BigDecimal precioUnitario,
        BigDecimal totalVenta,
        LocalDate fechaVenta,
        String rotacion
) {
}
