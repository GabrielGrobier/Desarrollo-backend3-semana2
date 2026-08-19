package cl.duoc.backendiii.semana2.decider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;

/**
 * Decider para controlar el flujo después del Step.
 *
 * A) Si el Step terminó con registros omitidos, lo dejamos registrado en el log.
 * B) Si no hubo problemas, también lo dejamos registrado.
 * C) En ambos casos devolvemos COMPLETED porque los errores fueron controlados.
 */
public class VentasJobDecider implements JobExecutionDecider {

    private static final Logger log = LoggerFactory.getLogger(VentasJobDecider.class);

    @Override
    public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {
        if (stepExecution != null && stepExecution.getSkipCount() > 0) {
            log.warn("Decider: el Job terminó con ventas omitidas. El proceso queda COMPLETED porque los errores fueron controlados.");
            return FlowExecutionStatus.COMPLETED;
        }

        log.info("Decider: el Job terminó sin omisiones.");
        return FlowExecutionStatus.COMPLETED;
    }
}
