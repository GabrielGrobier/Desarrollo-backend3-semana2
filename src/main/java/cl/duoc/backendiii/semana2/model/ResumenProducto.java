package cl.duoc.backendiii.semana2.model;

import java.math.BigDecimal;

/**
 * Acumulador del informe consolidado.
 *
 * A) Se agrupa por producto.
 * B) Se suman unidades vendidas y monto total.
 * C) Se calcula la rotación según la cantidad acumulada.
 */
public class ResumenProducto {

    private final String producto;
    private final String categoria;
    private int unidades;
    private BigDecimal total;

    public ResumenProducto(String producto, String categoria) {
        this.producto = producto;
        this.categoria = categoria;
        this.total = BigDecimal.ZERO;
    }

    public synchronized void agregar(VentaProcesada venta) {
        this.unidades += venta.cantidad();
        this.total = this.total.add(venta.totalVenta());
    }

    public String producto() {
        return producto;
    }

    public String categoria() {
        return categoria;
    }

    public int unidades() {
        return unidades;
    }

    public BigDecimal total() {
        return total;
    }

    public String rotacion() {
        if (unidades >= 25) {
            return "ALTA";
        }
        if (unidades >= 10) {
            return "MEDIA";
        }
        return "BAJA";
    }
}
