package cl.duoc.backendiii.semana2.model;

/**
 * Modelo de entrada.
 *
 * A) Representa una venta tal como llega desde los sistemas de punto de venta.
 * B) Todo llega como texto porque viene desde un archivo CSV.
 * C) El processor será responsable de validar y convertir estos datos.
 */
public record VentaSucursal(
        String idVenta,
        String sucursal,
        String producto,
        String categoria,
        String cantidad,
        String precioUnitario,
        String fechaVenta
) {
}
