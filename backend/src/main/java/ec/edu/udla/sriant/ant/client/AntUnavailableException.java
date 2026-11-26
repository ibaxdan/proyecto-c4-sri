package ec.edu.udla.sriant.ant.client;

/**
 * Excepcion lanzada cuando el portal web de la ANT no responde, excede el timeout o no puede parsearse.
 */
public class AntUnavailableException extends RuntimeException {

    public AntUnavailableException(String message) {
        super(message);
    }

    public AntUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
