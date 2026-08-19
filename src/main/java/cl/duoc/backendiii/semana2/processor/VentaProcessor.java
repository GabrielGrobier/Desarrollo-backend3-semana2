package cl.duoc.backendiii.semana2.processor;

import cl.duoc.backendiii.semana2.exception.VentaInvalidaException;
import cl.duoc.backendiii.semana2.model.VentaProcesada;
import cl.duoc.backendiii.semana2.model.VentaSucursal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Processor del caso FreshMart.
 *
 * A) Recibe una venta cruda desde el archivo CSV.
 * B) Valida reglas mínimas de negocio.
 * C) Convierte textos a tipos correctos.
 * D) Calcula el total de la venta.
 * E) Clasifica si el producto tiene rotación alta, media o baja en esa venta.
 */
public class VentaProcessor implements ItemProcessor<VentaSucursal, VentaProcesada> {

    private static final Logger log = LoggerFactory.getLogger(VentaProcessor.class);

    @Override
    public VentaProcesada process(VentaSucursal item) {
        // A) Limpiamos textos para evitar errores por espacios en el CSV.
        String idVenta = limpiar(item.idVenta());
        String sucursal = limpiar(item.sucursal());
        String producto = limpiar(item.producto());
        String categoria = limpiar(item.categoria());

        // B) Validamos campos obligatorios. Si algo viene vacío, la venta se omite.
        if (idVenta.isBlank() || sucursal.isBlank() || producto.isBlank() || categoria.isBlank()) {
            throw new VentaInvalidaException("Venta con campos obligatorios vacíos: " + idVenta);
        }

        // C) Convertimos cantidad y precio. Si no son válidos, se lanza excepción controlada.
        int cantidad = convertirCantidad(item.cantidad(), idVenta);
        BigDecimal precioUnitario = convertirPrecio(item.precioUnitario(), idVenta);

        // D) Convertimos la fecha. La demo espera formato ISO: yyyy-MM-dd.
        LocalDate fechaVenta = convertirFecha(item.fechaVenta(), idVenta);

        // E) Calculamos el total y una rotación simple para mostrar enriquecimiento de datos.
        BigDecimal totalVenta = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        String rotacion = clasificarRotacion(cantidad);

        // F) Este log sirve para mostrar en clase que el procesamiento ocurre en varios hilos.
        log.info("{} procesó venta {} producto {} total {}", Thread.currentThread().getName(), idVenta, producto, totalVenta);

        return new VentaProcesada(
                idVenta,
                sucursal,
                producto,
                categoria,
                cantidad,
                precioUnitario,
                totalVenta,
                fechaVenta,
                rotacion
        );
    }

    private String limpiar(String value) {
        return value == null ? "" : value.trim();
    }

    private int convertirCantidad(String value, String idVenta) {
        try {
            int cantidad = Integer.parseInt(limpiar(value));
            if (cantidad <= 0) {
                throw new VentaInvalidaException("Cantidad debe ser mayor a cero en venta " + idVenta);
            }
            return cantidad;
        } catch (NumberFormatException ex) {
            throw new VentaInvalidaException("Cantidad no numérica en venta " + idVenta);
        }
    }

    private BigDecimal convertirPrecio(String value, String idVenta) {
        try {
            BigDecimal precio = new BigDecimal(limpiar(value));
            if (precio.compareTo(BigDecimal.ZERO) <= 0) {
                throw new VentaInvalidaException("Precio debe ser mayor a cero en venta " + idVenta);
            }
            return precio;
        } catch (NumberFormatException ex) {
            throw new VentaInvalidaException("Precio no numérico en venta " + idVenta);
        }
    }

    private LocalDate convertirFecha(String value, String idVenta) {
        try {
            return LocalDate.parse(limpiar(value));
        } catch (Exception ex) {
            throw new VentaInvalidaException("Fecha inválida en venta " + idVenta + ". Usar yyyy-MM-dd");
        }
    }

    private String clasificarRotacion(int cantidad) {
        if (cantidad >= 20) {
            return "ALTA";
        }
        if (cantidad >= 10) {
            return "MEDIA";
        }
        return "BAJA";
    }
}
