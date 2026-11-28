package br.com.inovou.store.application.port.in;

import br.com.inovou.store.application.consulta.DadosDepoimento;
import br.com.inovou.store.domain.depoimento.Depoimento;

import java.util.List;

public interface GerenciarDepoimentosUseCase {

    List<Depoimento> listarTodos();

    Depoimento criar(DadosDepoimento dados);

    Depoimento atualizar(Long id, DadosDepoimento dados);

    void remover(Long id);
}
