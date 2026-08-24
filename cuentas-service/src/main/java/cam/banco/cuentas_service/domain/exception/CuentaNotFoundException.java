package cam.banco.cuentas_service.domain.exception;

public class CuentaNotFoundException extends RuntimeException {

    public CuentaNotFoundException(Long id) {
        super("Cuenta no encontrada: " + id);
    }
}
