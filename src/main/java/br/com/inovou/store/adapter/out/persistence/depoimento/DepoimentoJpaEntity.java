package br.com.inovou.store.adapter.out.persistence.depoimento;

import br.com.inovou.store.domain.depoimento.Depoimento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "depoimento")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DepoimentoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String autor;

    @Column(length = 120)
    private String produto;

    @Column(nullable = false)
    private int nota;

    @Column(nullable = false, length = 400)
    private String texto;

    @Column(nullable = false)
    private boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    DepoimentoJpaEntity(Depoimento depoimento) {
        this.criadoEm = depoimento.criadoEm();
        copiar(depoimento);
    }

    void copiar(Depoimento depoimento) {
        this.autor = depoimento.autor();
        this.produto = depoimento.produto();
        this.nota = depoimento.nota();
        this.texto = depoimento.texto();
        this.ativo = depoimento.ativo();
    }

    Depoimento paraDominio() {
        return new Depoimento(id, autor, produto, nota, texto, ativo, criadoEm);
    }
}
