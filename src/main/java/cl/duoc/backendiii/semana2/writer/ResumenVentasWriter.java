package cl.duoc.backendiii.semana2.writer;

import cl.duoc.backendiii.semana2.model.ResumenProducto;
import cl.duoc.backendiii.semana2.model.VentaProcesada;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import java.util.Collection;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Writer que consolida ventas por producto.
 *
 * A) En vez de escribir cada venta por separado, acumula un resumen.
 * B) Como el Step corre en paralelo, usamos ConcurrentHashMap.
 * C) Cada producto queda con unidades totales, monto total y rotación final.
 */
public class ResumenVentasWriter implements ItemWriter<VentaProcesada> {

    private final ConcurrentMap<String, ResumenProducto> resumenPorProducto = new ConcurrentHashMap<>();

    @Override
    public void write(Chunk<? extends VentaProcesada> chunk) {
        for (VentaProcesada venta : chunk) {
            resumenPorProducto
                    .computeIfAbsent(venta.producto(), producto -> new ResumenProducto(producto, venta.categoria()))
                    .agregar(venta);
        }
    }

    public Collection<ResumenProducto> obtenerResumenOrdenado() {
        return resumenPorProducto.values().stream()
                .sorted(Comparator.comparing(ResumenProducto::producto))
                .toList();
    }
}
