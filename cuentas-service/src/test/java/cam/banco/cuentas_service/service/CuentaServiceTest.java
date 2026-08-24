package cam.banco.cuentas_service.service;

import cam.banco.cuentas_service.domain.Cuenta;
import cam.banco.cuentas_service.domain.exception.CuentaNotFoundException;
import cam.banco.cuentas_service.repository.CuentaRepository;
import cam.banco.cuentas_service.web.dto.CrearCuentaRequest;
import cam.banco.cuentas_service.web.dto.CuentaResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

    @Mock
    private CuentaRepository repository;

    private CuentaService service;

    @BeforeEach
    void setUp() {
        service = new CuentaService(repository);
    }

    @Test
    void crear_deberiaGuardarYRetornarLaCuentaCreada() {
        CrearCuentaRequest request = new CrearCuentaRequest("001-123", "Ana Ruiz", BigDecimal.valueOf(500));
        Cuenta guardada = new Cuenta("001-123", "Ana Ruiz", BigDecimal.valueOf(500));
        when(repository.save(any(Cuenta.class))).thenReturn(guardada);

        CuentaResponse response = service.crear(request);

        assertThat(response.numero()).isEqualTo("001-123");
        assertThat(response.titular()).isEqualTo("Ana Ruiz");
        assertThat(response.saldo()).isEqualByComparingTo("500");
        verify(repository).save(any(Cuenta.class));
    }

    @Test
    void listarTodas_deberiaRetornarTodasLasCuentasMapeadas() {
        Cuenta cuenta = new Cuenta("001-123", "Ana Ruiz", BigDecimal.valueOf(500));
        when(repository.findAll()).thenReturn(List.of(cuenta));

        List<CuentaResponse> resultado = service.listarTodas();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).numero()).isEqualTo("001-123");
    }

    @Test
    void buscarPorId_cuandoLaCuentaExiste_deberiaRetornarla() {
        Cuenta cuenta = new Cuenta("001-123", "Ana Ruiz", BigDecimal.valueOf(500));
        when(repository.findById(1L)).thenReturn(Optional.of(cuenta));

        CuentaResponse response = service.buscarPorId(1L);

        assertThat(response.numero()).isEqualTo("001-123");
    }

    @Test
    void buscarPorId_cuandoNoExiste_deberiaLanzarCuentaNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(CuentaNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void eliminar_cuandoNoExiste_deberiaLanzarCuentaNotFoundExceptionYNoBorrar() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.eliminar(99L))
                .isInstanceOf(CuentaNotFoundException.class);

        verify(repository, never()).deleteById(any());
    }

    @Test
    void eliminar_cuandoExiste_deberiaEliminarla() {
        when(repository.existsById(1L)).thenReturn(true);

        service.eliminar(1L);

        verify(repository).deleteById(1L);
    }
}
