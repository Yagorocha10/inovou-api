package br.com.inovou.store.adapter.in.web.depoimento;

import br.com.inovou.store.application.port.in.ListarDepoimentosUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/depoimentos")
public class DepoimentoController {

    private final ListarDepoimentosUseCase listarDepoimentos;

    public DepoimentoController(ListarDepoimentosUseCase listarDepoimentos) {
        this.listarDepoimentos = listarDepoimentos;
    }

    @GetMapping
    public List<DepoimentoResponse> listar(@RequestParam(name = "limite", defaultValue = "3") int limite) {
        return listarDepoimentos.listarPublicados(limite).stream().map(DepoimentoResponse::de).toList();
    }
}
