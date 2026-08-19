package cl.duoc.backendiii.semana2.exception;

/**
 * Excepción de negocio para datos inválidos.
 *
 * A) No todo error debe detener el batch completo.
 * B) Si una venta viene mala, la omitimos y seguimos con las demás.
 * C) Esta excepción será controlada por una SkipPolicy.
 */
public class VentaInvalidaException extends RuntimeException {

    public VentaInvalidaException(String message) {
        super(message);
    }
}
