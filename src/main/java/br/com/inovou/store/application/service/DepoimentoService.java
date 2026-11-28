package br.com.inovou.store.application.service;

import br.com.inovou.store.application.consulta.DadosDepoimento;
import br.com.inovou.store.application.port.in.GerenciarDepoimentosUseCase;
import br.com.inovou.store.application.port.in.ListarDepoimentosUseCase;
import br.com.inovou.store.application.port.out.DepoimentoRepositoryPort;
import br.com.inovou.store.domain.depoimento.Depoimento;
import br.com.inovou.store.domain.exception.RecursoNaoEncontradoException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class DepoimentoService implements GerenciarDepoimentosUseCase, ListarDepoimentosUseCase {

    private static final int LIMITE_MAXIMO_PUBLICADOS = 12;

    private final DepoimentoRepositoryPort depoimentoRepository;
    private final Clock relogio;

    public DepoimentoService(DepoimentoRepositoryPort depoimentoRepository, Clock relogio) {
        this.depoimentoRepository = depoimentoRepository;
        this.relogio = relogio;
    }

    @Override
    public List<Depoimento> listarTodos() {
        return depoimentoRepository.listarTodos();
    }

    @Override
    public Depoimento criar(DadosDepoimento dados) {
        Depoimento depoimento = Depoimento.novo(dados.autor(), dados.produto(), dados.nota(), dados.texto(),
                dados.ativo(), LocalDateTime.now(relogio));
        return depoimentoRepository.salvar(depoimento);
    }

    @Override
    public Depoimento atualizar(Long id, DadosDepoimento dados) {
        Depoimento atual = buscar(id);
        return depoimentoRepository.salvar(
                atual.alterado(dados.autor(), dados.produto(), dados.nota(), dados.texto(), dados.ativo()));
    }

    @Override
    public void remover(Long id) {
        buscar(id);
        depoimentoRepository.remover(id);
    }

    @Override
    public List<Depoimento> listarPublicados(int limite) {
        int limiteValido = Math.clamp(limite, 1, LIMITE_MAXIMO_PUBLICADOS);
        return depoimentoRepository.listarAtivos(limiteValido);
    }

    private Depoimento buscar(Long id) {
        return depoimentoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Depoimento não encontrado"));
    }
}
