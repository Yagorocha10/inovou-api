package br.com.inovou.store.adapter.in.web.admin;

import br.com.inovou.store.application.port.in.GerenciarDepoimentosUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/depoimentos")
public class AdminDepoimentoController {

    private final GerenciarDepoimentosUseCase depoimentos;

    public AdminDepoimentoController(GerenciarDepoimentosUseCase depoimentos) {
        this.depoimentos = depoimentos;
    }

    @GetMapping
    public List<DepoimentoAdminResponse> listar() {
        return depoimentos.listarTodos().stream().map(DepoimentoAdminResponse::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepoimentoAdminResponse criar(@Valid @RequestBody DepoimentoRequest request) {
        return DepoimentoAdminResponse.de(depoimentos.criar(request.paraDados()));
    }

    @PutMapping("/{id}")
    public DepoimentoAdminResponse atualizar(@PathVariable("id") Long id,
                                             @Valid @RequestBody DepoimentoRequest request) {
        return DepoimentoAdminResponse.de(depoimentos.atualizar(id, request.paraDados()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable("id") Long id) {
        depoimentos.remover(id);
    }
}
