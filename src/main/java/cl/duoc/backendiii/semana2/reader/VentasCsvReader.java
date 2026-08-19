package cl.duoc.backendiii.semana2.reader;

import cl.duoc.backendiii.semana2.model.VentaSucursal;
import org.springframework.batch.item.ItemReader;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reader simple para el archivo CSV de ventas.
 *
 * A) Carga el archivo de entrada desde resources/input.
 * B) Salta la cabecera del CSV.
 * C) Entrega una venta a la vez a Spring Batch.
 * D) El método read() es synchronized porque el Step procesa chunks en paralelo.
 */
public class VentasCsvReader implements ItemReader<VentaSucursal> {

    private final List<VentaSucursal> ventas;
    private int indiceActual = 0;

    public VentasCsvReader(String resourcePath) throws IOException {
        this.ventas = cargarVentas(resourcePath);
    }

    @Override
    public synchronized VentaSucursal read() {
        if (indiceActual >= ventas.size()) {
            return null;
        }
        return ventas.get(indiceActual++);
    }

    private List<VentaSucursal> cargarVentas(String resourcePath) throws IOException {
        List<VentaSucursal> resultado = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(resourcePath);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = reader.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false;
                    continue;
                }

                String[] campos = linea.split(";", -1);
                if (campos.length != 7) {
                    continue;
                }

                resultado.add(new VentaSucursal(
                        campos[0],
                        campos[1],
                        campos[2],
                        campos[3],
                        campos[4],
                        campos[5],
                        campos[6]
                ));
            }
        }

        return resultado;
    }
}
