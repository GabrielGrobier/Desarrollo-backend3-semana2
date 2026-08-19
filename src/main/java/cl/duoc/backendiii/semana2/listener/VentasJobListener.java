package cl.duoc.backendiii.semana2.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

/**
 * Listener del Job completo.
 *
 * A) Sirve para mostrar el inicio y término del proceso batch.
 * B) En un sistema real podría notificar, auditar o registrar métricas.
 * C) En la clase nos ayuda a ver claramente el estado final del Job.
 */
public class VentasJobListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(VentasJobListener.class);

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("A) Iniciando Job FreshMart: consolidación diaria de ventas");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        log.info("B) Job terminado con estado {}", jobExecution.getStatus());
        log.info("C) Revisar output/resumen_ventas.csv y, si existe, output/errores.csv");
    }
}
