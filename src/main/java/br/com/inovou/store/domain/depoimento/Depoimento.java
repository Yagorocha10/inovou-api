package br.com.inovou.store.domain.depoimento;

import br.com.inovou.store.domain.exception.DomainException;

import java.time.LocalDateTime;

public record Depoimento(Long id, String autor, String produto, int nota, String texto, boolean ativo,
                         LocalDateTime criadoEm) {

    public static final int NOTA_MINIMA = 1;
    public static final int NOTA_MAXIMA = 5;
    public static final int TAMANHO_MAXIMO_AUTOR = 80;
    public static final int TAMANHO_MAXIMO_PRODUTO = 120;
    public static final int TAMANHO_MAXIMO_TEXTO = 400;

    public Depoimento {
        if (autor == null || autor.isBlank()) {
            throw new DomainException("Informe o nome do cliente");
        }
        autor = autor.strip();
        if (autor.length() > TAMANHO_MAXIMO_AUTOR) {
            throw new DomainException("O nome do cliente pode ter no máximo %d caracteres"
                    .formatted(TAMANHO_MAXIMO_AUTOR));
        }
        produto = (produto == null || produto.isBlank()) ? null : produto.strip();
        if (produto != null && produto.length() > TAMANHO_MAXIMO_PRODUTO) {
            throw new DomainException("O produto comprado pode ter no máximo %d caracteres"
                    .formatted(TAMANHO_MAXIMO_PRODUTO));
        }
        if (nota < NOTA_MINIMA || nota > NOTA_MAXIMA) {
            throw new DomainException("A nota deve ser de %d a %d estrelas".formatted(NOTA_MINIMA, NOTA_MAXIMA));
        }
        if (texto == null || texto.isBlank()) {
            throw new DomainException("Escreva o que o cliente disse");
        }
        texto = texto.strip();
        if (texto.length() > TAMANHO_MAXIMO_TEXTO) {
            throw new DomainException("O depoimento pode ter no máximo %d caracteres"
                    .formatted(TAMANHO_MAXIMO_TEXTO));
        }
        if (criadoEm == null) {
            throw new DomainException("O depoimento precisa da data de cadastro");
        }
    }

    public static Depoimento novo(String autor, String produto, int nota, String texto, boolean ativo,
                                  LocalDateTime agora) {
        return new Depoimento(null, autor, produto, nota, texto, ativo, agora);
    }

    public Depoimento alterado(String novoAutor, String novoProduto, int novaNota, String novoTexto,
                               boolean ativoAgora) {
        return new Depoimento(id, novoAutor, novoProduto, novaNota, novoTexto, ativoAgora, criadoEm);
    }
}
