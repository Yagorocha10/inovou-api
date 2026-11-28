package br.com.inovou.store.application.consulta;

import java.math.BigDecimal;
import java.util.List;

public record DadosProduto(String nome, String descricao, BigDecimal preco, BigDecimal precoAnterior, int estoque,
                           Long categoriaId, boolean ativo, List<String> caracteristicas) {

    public DadosProduto(String nome, String descricao, BigDecimal preco, BigDecimal precoAnterior, int estoque,
                        Long categoriaId, boolean ativo) {
        this(nome, descricao, preco, precoAnterior, estoque, categoriaId, ativo, null);
    }

    public DadosProduto(String nome, String descricao, BigDecimal preco, int estoque, Long categoriaId,
                        boolean ativo) {
        this(nome, descricao, preco, null, estoque, categoriaId, ativo, null);
    }
}
