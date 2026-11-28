package br.com.inovou.store.adapter.in.web.admin;

import br.com.inovou.store.domain.depoimento.Depoimento;

import java.time.LocalDateTime;

public record DepoimentoAdminResponse(Long id, String autor, String produto, int nota, String texto, boolean ativo,
                                      LocalDateTime criadoEm) {

    static DepoimentoAdminResponse de(Depoimento depoimento) {
        return new DepoimentoAdminResponse(depoimento.id(), depoimento.autor(), depoimento.produto(),
                depoimento.nota(), depoimento.texto(), depoimento.ativo(), depoimento.criadoEm());
    }
}
