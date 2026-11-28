package br.com.inovou.store.adapter.in.web.admin;

import br.com.inovou.store.application.consulta.DadosDepoimento;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DepoimentoRequest(
        @NotBlank(message = "Informe o nome do cliente")
        @Size(max = 80, message = "O nome do cliente pode ter no máximo 80 caracteres")
        String autor,
        @Size(max = 120, message = "O produto comprado pode ter no máximo 120 caracteres")
        String produto,
        @NotNull(message = "Escolha a nota")
        @Min(value = 1, message = "A nota deve ser de 1 a 5 estrelas")
        @Max(value = 5, message = "A nota deve ser de 1 a 5 estrelas")
        Integer nota,
        @NotBlank(message = "Escreva o que o cliente disse")
        @Size(max = 400, message = "O depoimento pode ter no máximo 400 caracteres")
        String texto,
        boolean ativo) {

    DadosDepoimento paraDados() {
        return new DadosDepoimento(autor, produto, nota, texto, ativo);
    }
}
