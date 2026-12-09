package cl.duoc.excepcion;

public class RegistroException extends RuntimeException {
    public RegistroException(String message) {
        super(message);
    }

    public RegistroException(String mensaje, Throwable causa) {
        super (mensaje , causa);
    }
}
