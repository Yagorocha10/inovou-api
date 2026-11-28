package br.com.inovou.store.application.port.out;

import br.com.inovou.store.domain.depoimento.Depoimento;

import java.util.List;
import java.util.Optional;

public interface DepoimentoRepositoryPort {

    List<Depoimento> listarTodos();

    List<Depoimento> listarAtivos(int limite);

    Optional<Depoimento> buscarPorId(Long id);

    Depoimento salvar(Depoimento depoimento);

    void remover(Long id);
}
