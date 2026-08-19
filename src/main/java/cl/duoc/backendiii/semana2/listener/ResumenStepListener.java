package cl.duoc.backendiii.semana2.listener;

import cl.duoc.backendiii.semana2.model.ResumenProducto;
import cl.duoc.backendiii.semana2.writer.ResumenVentasWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Listener del Step.
 *
 * A) Se ejecuta antes y después del Step.
 * B) Al final crea output/resumen_ventas.csv con el consolidado.
 * C) También cambia el ExitStatus si hubo errores omitidos.
 */
public class ResumenStepListener implements StepExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(ResumenStepListener.class);
    private static final Path OUTPUT_FILE = Path.of("output/resumen_ventas.csv");

    private final ResumenVentasWriter resumenVentasWriter;

    public ResumenStepListener(ResumenVentasWriter resumenVentasWriter) {
        this.resumenVentasWriter = resumenVentasWriter;
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        log.info("A) Iniciando Step {}", stepExecution.getStepName());
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        escribirResumen();

        log.info("B) Step finalizado. Leídos: {}, escritos: {}, omitidos: {}",
                stepExecution.getReadCount(),
                stepExecution.getWriteCount(),
                stepExecution.getSkipCount());

        if (stepExecution.getSkipCount() > 0) {
            log.warn("C) El Step terminó con ventas omitidas. Revisar output/errores.csv");
        }

        // D) Dejamos el Step como COMPLETED para que el flujo pueda avanzar al Decider.
        // El Decider será quien revise el skipCount y clasifique el resultado final.
        return ExitStatus.COMPLETED;
    }

    private void escribirResumen() {
        try {
            Files.createDirectories(OUTPUT_FILE.getParent());
            StringBuilder out = new StringBuilder("producto;categoria;unidades;monto_total;rotacion\n");

            for (ResumenProducto resumen : resumenVentasWriter.obtenerResumenOrdenado()) {
                out.append(resumen.producto()).append(';')
                        .append(resumen.categoria()).append(';')
                        .append(resumen.unidades()).append(';')
                        .append(resumen.total().toPlainString()).append(';')
                        .append(resumen.rotacion()).append('\n');
            }

            Files.writeString(OUTPUT_FILE, out.toString());
            log.info("Resumen consolidado generado en {}", OUTPUT_FILE);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo escribir resumen de ventas", ex);
        }
    }
}
