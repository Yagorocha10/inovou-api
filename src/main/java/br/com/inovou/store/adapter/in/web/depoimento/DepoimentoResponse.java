package br.com.inovou.store.adapter.in.web.depoimento;

import br.com.inovou.store.domain.depoimento.Depoimento;

public record DepoimentoResponse(String autor, String produto, int nota, String texto) {

    static DepoimentoResponse de(Depoimento depoimento) {
        return new DepoimentoResponse(depoimento.autor(), depoimento.produto(), depoimento.nota(),
                depoimento.texto());
    }
}
