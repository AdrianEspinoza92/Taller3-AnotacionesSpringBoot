package cam.banco.cuentas_service.web;

import cam.banco.cuentas_service.service.CuentaService;
import cam.banco.cuentas_service.web.dto.CrearCuentaRequest;
import cam.banco.cuentas_service.web.dto.CuentaResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final CuentaService service;

    public CuentaController(CuentaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CuentaResponse> crear(
            @Valid @RequestBody CrearCuentaRequest request) {
        CuentaResponse creada = service.crear(request);
        return ResponseEntity.status(201).body(creada);
    }

    @GetMapping
    public List<CuentaResponse> listar() {
        return service.listarTodas();
    }

    @GetMapping("/{id}")
    public CuentaResponse obtener(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
