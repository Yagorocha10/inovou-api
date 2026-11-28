package br.com.inovou.store.domain.produto;

import br.com.inovou.store.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CaracteristicasProdutoTest {

    private Produto console() {
        return Produto.novo("Console portátil R36S", "", new BigDecimal("329.90"), 5,
                new Categoria(2L, "Games", "games"));
    }

    @Test
    void deveComecarSemCaracteristicas() {
        assertThat(console().getCaracteristicas()).isEmpty();
    }

    @Test
    void deveLimparEspacosEDescartarLinhasVazias() {
        Produto produto = console();

        produto.definirCaracteristicas(Arrays.asList("  Tela IPS 3,5\"  ", "", null, "Bateria 3500mAh"));

        assertThat(produto.getCaracteristicas()).containsExactly("Tela IPS 3,5\"", "Bateria 3500mAh");
    }

    @Test
    void deveAceitarListaNulaComoNenhumaCaracteristica() {
        Produto produto = console();
        produto.definirCaracteristicas(List.of("Tela IPS"));

        produto.definirCaracteristicas(null);

        assertThat(produto.getCaracteristicas()).isEmpty();
    }

    @Test
    void deveAceitarNoMaximoSeisCaracteristicas() {
        Produto produto = console();

        assertThatThrownBy(() -> produto.definirCaracteristicas(List.of("1", "2", "3", "4", "5", "6", "7")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("6");
    }

    @Test
    void deveRecusarCaracteristicaLongaOuComQuebraDeLinha() {
        Produto produto = console();

        assertThatThrownBy(() -> produto.definirCaracteristicas(List.of("x".repeat(61))))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("60");
        assertThatThrownBy(() -> produto.definirCaracteristicas(List.of("Tela\nIPS")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("linha");
    }

    @Test
    void naoDeveDeixarAlterarAListaPorFora() {
        Produto produto = console();
        produto.definirCaracteristicas(List.of("Tela IPS"));

        assertThatThrownBy(() -> produto.getCaracteristicas().add("Outra"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
