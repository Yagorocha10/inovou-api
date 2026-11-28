package br.com.inovou.store.application.service;

import br.com.inovou.store.application.consulta.DadosDepoimento;
import br.com.inovou.store.application.port.out.DepoimentoRepositoryPort;
import br.com.inovou.store.domain.depoimento.Depoimento;
import br.com.inovou.store.domain.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepoimentoServiceTest {

    private static final ZoneId BELEM = ZoneId.of("America/Belem");
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 28, 10, 0);

    @Mock
    private DepoimentoRepositoryPort depoimentoRepository;

    private DepoimentoService service;

    @BeforeEach
    void setUp() {
        Clock relogio = Clock.fixed(AGORA.atZone(BELEM).toInstant(), BELEM);
        service = new DepoimentoService(depoimentoRepository, relogio);
    }

    @Test
    void deveCriarComADataDoRelogio() {
        when(depoimentoRepository.salvar(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Depoimento criado = service.criar(new DadosDepoimento("Ana P.", "Fone", 5, "Chegou rápido", true));

        assertThat(criado.criadoEm()).isEqualTo(AGORA);
        assertThat(criado.autor()).isEqualTo("Ana P.");
    }

    @Test
    void deveAtualizarMantendoADataOriginal() {
        LocalDateTime ontem = AGORA.minusDays(1);
        when(depoimentoRepository.buscarPorId(3L))
                .thenReturn(Optional.of(new Depoimento(3L, "Ana", null, 4, "Bom", true, ontem)));
        when(depoimentoRepository.salvar(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Depoimento atualizado = service.atualizar(3L, new DadosDepoimento("Ana P.", "Fone", 5, "Ótimo", false));

        ArgumentCaptor<Depoimento> salvo = ArgumentCaptor.forClass(Depoimento.class);
        verify(depoimentoRepository).salvar(salvo.capture());
        assertThat(salvo.getValue().id()).isEqualTo(3L);
        assertThat(atualizado.criadoEm()).isEqualTo(ontem);
        assertThat(atualizado.ativo()).isFalse();
    }

    @Test
    void deveAvisarQuandoODepoimentoNaoExiste() {
        when(depoimentoRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.atualizar(99L, new DadosDepoimento("Ana", null, 5, "Bom", true)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.remover(99L)).isInstanceOf(RecursoNaoEncontradoException.class);
        verify(depoimentoRepository, never()).remover(any());
    }

    @Test
    void deveRemoverQuandoExiste() {
        when(depoimentoRepository.buscarPorId(3L))
                .thenReturn(Optional.of(new Depoimento(3L, "Ana", null, 4, "Bom", true, AGORA)));

        service.remover(3L);

        verify(depoimentoRepository).remover(3L);
    }

    @Test
    void deveLimitarQuantosDepoimentosPublicadosVoltam() {
        when(depoimentoRepository.listarAtivos(anyInt())).thenReturn(List.of());

        service.listarPublicados(0);
        service.listarPublicados(500);

        verify(depoimentoRepository).listarAtivos(1);
        verify(depoimentoRepository).listarAtivos(12);
    }
}
