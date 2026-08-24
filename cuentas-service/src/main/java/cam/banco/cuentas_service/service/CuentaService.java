package cam.banco.cuentas_service.service;

import cam.banco.cuentas_service.domain.Cuenta;
import cam.banco.cuentas_service.domain.exception.CuentaNotFoundException;
import cam.banco.cuentas_service.repository.CuentaRepository;
import cam.banco.cuentas_service.web.dto.CrearCuentaRequest;
import cam.banco.cuentas_service.web.dto.CuentaResponse;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CuentaService {

    private final CuentaRepository repository;

    public CuentaService(CuentaRepository repository) {
        this.repository = repository;
    }

    public CuentaResponse crear(CrearCuentaRequest request) {
        Cuenta cuenta = new Cuenta(
                request.numero(), request.titular(), request.saldoInicial());
        Cuenta guardada = repository.save(cuenta);
        return toResponse(guardada);
    }

    public List<CuentaResponse> listarTodas() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public CuentaResponse buscarPorId(Long id) {
        Cuenta cuenta = repository.findById(id)
                .orElseThrow(() -> new CuentaNotFoundException(id));
        return toResponse(cuenta);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new CuentaNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private CuentaResponse toResponse(Cuenta c) {
        return new CuentaResponse(
                c.getId(), c.getNumero(), c.getTitular(), c.getSaldo());
    }
}
