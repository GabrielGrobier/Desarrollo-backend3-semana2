package cl.duoc.backendiii.semana2.policy;

import cl.duoc.backendiii.semana2.exception.VentaInvalidaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.step.skip.SkipLimitExceededException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.item.file.FlatFileParseException;

/**
 * Política de omisión de errores.
 *
 * A) Define qué errores se pueden saltar sin detener el Job.
 * B) En esta demo saltamos ventas inválidas y líneas mal formadas del CSV.
 * C) Limitamos la cantidad de omisiones para no esconder un archivo completamente malo.
 */
public class VentaSkipPolicy implements SkipPolicy {

    private static final Logger log = LoggerFactory.getLogger(VentaSkipPolicy.class);
    private static final int LIMITE_OMISIONES = 10;

    @Override
    public boolean shouldSkip(Throwable throwable, long skipCount) throws SkipLimitExceededException {
        boolean errorControlado = throwable instanceof VentaInvalidaException
                || throwable instanceof FlatFileParseException;

        boolean dentroDelLimite = skipCount < LIMITE_OMISIONES;

        if (errorControlado && dentroDelLimite) {
            log.warn("Se omitirá registro inválido. Omisiones actuales: {}. Motivo: {}", skipCount, throwable.getMessage());
            return true;
        }

        return false;
    }
}
