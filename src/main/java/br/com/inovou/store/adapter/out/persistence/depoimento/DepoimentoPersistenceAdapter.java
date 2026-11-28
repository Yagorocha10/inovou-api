package br.com.inovou.store.adapter.out.persistence.depoimento;

import br.com.inovou.store.application.port.out.DepoimentoRepositoryPort;
import br.com.inovou.store.domain.depoimento.Depoimento;
import br.com.inovou.store.domain.exception.RecursoNaoEncontradoException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class DepoimentoPersistenceAdapter implements DepoimentoRepositoryPort {

    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Direction.DESC, "criadoEm", "id");

    private final DepoimentoJpaRepository depoimentoJpaRepository;

    public DepoimentoPersistenceAdapter(DepoimentoJpaRepository depoimentoJpaRepository) {
        this.depoimentoJpaRepository = depoimentoJpaRepository;
    }

    @Override
    public List<Depoimento> listarTodos() {
        return depoimentoJpaRepository.findAll(MAIS_RECENTES_PRIMEIRO).stream()
                .map(DepoimentoJpaEntity::paraDominio)
                .toList();
    }

    @Override
    public List<Depoimento> listarAtivos(int limite) {
        return depoimentoJpaRepository.findByAtivoTrue(PageRequest.of(0, limite, MAIS_RECENTES_PRIMEIRO)).stream()
                .map(DepoimentoJpaEntity::paraDominio)
                .toList();
    }

    @Override
    public Optional<Depoimento> buscarPorId(Long id) {
        return depoimentoJpaRepository.findById(id).map(DepoimentoJpaEntity::paraDominio);
    }

    @Override
    @Transactional
    public Depoimento salvar(Depoimento depoimento) {
        DepoimentoJpaEntity entidade;
        if (depoimento.id() == null) {
            entidade = new DepoimentoJpaEntity(depoimento);
        } else {
            entidade = depoimentoJpaRepository.findById(depoimento.id())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Depoimento não encontrado"));
            entidade.copiar(depoimento);
        }
        return depoimentoJpaRepository.saveAndFlush(entidade).paraDominio();
    }

    @Override
    @Transactional
    public void remover(Long id) {
        depoimentoJpaRepository.deleteById(id);
    }
}
