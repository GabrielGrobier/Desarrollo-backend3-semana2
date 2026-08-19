package cl.duoc.backendiii.semana2.listener;

import cl.duoc.backendiii.semana2.model.VentaSucursal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Listener de errores omitidos.
 *
 * A) Spring Batch llama a este listener cuando un registro es saltado.
 * B) Guardamos el error en output/errores.csv para revisarlo después.
 * C) Esto permite que el Job continúe sin perder trazabilidad.
 */
@Component
@StepScope
public class ErrorFileSkipListener implements SkipListener<VentaSucursal, Object> {

    private static final Logger log = LoggerFactory.getLogger(ErrorFileSkipListener.class);
    private static final Path ERROR_FILE = Path.of("output/errores.csv");

    public ErrorFileSkipListener() throws IOException {
        Files.createDirectories(ERROR_FILE.getParent());
        Files.writeString(
                ERROR_FILE,
                "etapa;id_venta;motivo\n",
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }

    @Override
    public void onSkipInRead(Throwable throwable) {
        escribirError("READ", "SIN_ID", throwable.getMessage());
    }

    @Override
    public void onSkipInProcess(VentaSucursal item, Throwable throwable) {
        String idVenta = item == null ? "SIN_ID" : item.idVenta();
        escribirError("PROCESS", idVenta, throwable.getMessage());
    }

    @Override
    public void onSkipInWrite(Object item, Throwable throwable) {
        escribirError("WRITE", "SIN_ID", throwable.getMessage());
    }

    private synchronized void escribirError(String etapa, String idVenta, String motivo) {
        try {
            String linea = etapa + ";" + limpiar(idVenta) + ";" + limpiar(motivo) + "\n";
            Files.writeString(ERROR_FILE, linea, StandardOpenOption.APPEND);
            log.warn("Error registrado en {} para venta {}", ERROR_FILE, idVenta);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo escribir archivo de errores", ex);
        }
    }

    private String limpiar(String value) {
        return value == null ? "" : value.replace(";", ",").replace("\n", " ").trim();
    }
}
