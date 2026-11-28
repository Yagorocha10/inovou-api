package br.com.inovou.store.domain.depoimento;

import br.com.inovou.store.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DepoimentoTest {

    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 28, 10, 0);

    @Test
    void deveLimparOsTextosEDeixarProdutoVazioComoNulo() {
        Depoimento depoimento = Depoimento.novo("  Ana P.  ", "   ", 5, "  Chegou rápido.  ", true, AGORA);

        assertThat(depoimento.id()).isNull();
        assertThat(depoimento.autor()).isEqualTo("Ana P.");
        assertThat(depoimento.produto()).isNull();
        assertThat(depoimento.texto()).isEqualTo("Chegou rápido.");
        assertThat(depoimento.criadoEm()).isEqualTo(AGORA);
    }

    @Test
    void deveExigirNomeTextoENotaValida() {
        assertThatThrownBy(() -> Depoimento.novo(" ", null, 5, "Bom", true, AGORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("nome");
        assertThatThrownBy(() -> Depoimento.novo("Ana", null, 5, "  ", true, AGORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("cliente disse");
        assertThatThrownBy(() -> Depoimento.novo("Ana", null, 0, "Bom", true, AGORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("1 a 5");
        assertThatThrownBy(() -> Depoimento.novo("Ana", null, 6, "Bom", true, AGORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("1 a 5");
    }

    @Test
    void deveRecusarTextosMaioresQueOLimite() {
        assertThatThrownBy(() -> Depoimento.novo("A".repeat(81), null, 5, "Bom", true, AGORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("80");
        assertThatThrownBy(() -> Depoimento.novo("Ana", "P".repeat(121), 5, "Bom", true, AGORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("120");
        assertThatThrownBy(() -> Depoimento.novo("Ana", null, 5, "T".repeat(401), true, AGORA))
                .isInstanceOf(DomainException.class).hasMessageContaining("400");
    }

    @Test
    void deveManterIdEDataAoAlterar() {
        Depoimento original = new Depoimento(9L, "Ana", "Fone", 4, "Bom", true, AGORA);

        Depoimento alterado = original.alterado("Ana P.", "Fone Bluetooth", 5, "Muito bom", false);

        assertThat(alterado.id()).isEqualTo(9L);
        assertThat(alterado.criadoEm()).isEqualTo(AGORA);
        assertThat(alterado.autor()).isEqualTo("Ana P.");
        assertThat(alterado.nota()).isEqualTo(5);
        assertThat(alterado.ativo()).isFalse();
    }
}
