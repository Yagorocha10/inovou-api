package br.com.inovou.store.adapter.out.persistence.depoimento;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepoimentoJpaRepository extends JpaRepository<DepoimentoJpaEntity, Long> {

    List<DepoimentoJpaEntity> findByAtivoTrue(Pageable pageable);
}
