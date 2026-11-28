package br.com.inovou.store.application.port.out;

import br.com.inovou.store.application.consulta.FiltroProdutos;
import br.com.inovou.store.application.consulta.FiltroProdutosAdmin;
import br.com.inovou.store.application.consulta.Pagina;
import br.com.inovou.store.application.consulta.Paginacao;
import br.com.inovou.store.domain.produto.Produto;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepositoryPort {

    Pagina<Produto> buscarAtivos(FiltroProdutos filtro, Paginacao paginacao);

    Optional<Produto> buscarAtivoPorSlug(String slug);

    Optional<Produto> buscarPorId(Long id);

    List<Produto> buscarDisponiveisMaisRecentes(int limite);

    List<Produto> buscarMaisVendidos(int limite);

    long contarVendidos(Long produtoId);

    boolean baixarEstoque(Long produtoId, int quantidade);

    void reporEstoque(Long produtoId, int quantidade);

    Pagina<Produto> buscarParaAdmin(FiltroProdutosAdmin filtro, Paginacao paginacao);

    boolean existeComNome(String nome, Long ignorarId);

    Produto salvar(Produto produto);

    long contarAtivosSemEstoque();
}
