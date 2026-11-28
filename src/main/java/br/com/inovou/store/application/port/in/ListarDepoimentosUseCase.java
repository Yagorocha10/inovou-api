package br.com.inovou.store.application.port.in;

import br.com.inovou.store.domain.depoimento.Depoimento;

import java.util.List;

public interface ListarDepoimentosUseCase {

    List<Depoimento> listarPublicados(int limite);
}
