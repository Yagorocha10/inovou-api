package br.com.inovou.store.adapter.out.persistence.produto;

import br.com.inovou.store.domain.produto.Categoria;
import br.com.inovou.store.domain.produto.ImagemProduto;
import br.com.inovou.store.domain.produto.Produto;

import java.util.Arrays;
import java.util.List;

public final class ProdutoPersistenceMapper {

    private ProdutoPersistenceMapper() {
    }

    public static Categoria paraDominio(CategoriaJpaEntity entidade) {
        return new Categoria(entidade.getId(), entidade.getNome(), entidade.getSlug());
    }

    public static Produto paraDominio(ProdutoJpaEntity entidade) {
        Produto produto = new Produto(
                entidade.getId(),
                entidade.getNome(),
                entidade.getSlug(),
                entidade.getDescricao(),
                entidade.getPreco(),
                entidade.getPrecoAnterior(),
                entidade.getEstoque(),
                entidade.isAtivo(),
                paraDominio(entidade.getCategoria()),
                entidade.getImagens().stream()
                        .map(imagem -> new ImagemProduto(imagem.getId(), imagem.getUrl(), imagem.getOrdem()))
                        .toList());
        produto.definirCaracteristicas(separarCaracteristicas(entidade.getCaracteristicas()));
        return produto;
    }

    public static String juntarCaracteristicas(List<String> caracteristicas) {
        return caracteristicas == null ? "" : String.join("\n", caracteristicas);
    }

    static List<String> separarCaracteristicas(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return Arrays.stream(texto.split("\n")).filter(linha -> !linha.isBlank()).toList();
    }
}
