package br.com.inovou.store.adapter.in.web.produto;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class ProdutoVendidosIntegracaoTest {

    private static final String CONSOLE = "console-portatil-r36";

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mockMvc;
    private String admin;
    private String cliente;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        admin = token(mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@inovoustore.local\",\"senha\":\"admin12345\"}")));
        cliente = token(mockMvc.perform(post("/api/auth/cadastro").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Carlos Lima\",\"email\":\"vendidos-%s@teste.com\",\"senha\":\"senhaForte1\"}"
                        .formatted(UUID.randomUUID()))));
    }

    private String token(ResultActions resposta) throws Exception {
        return "Bearer " + JsonPath.read(resposta.andReturn().getResponse().getContentAsString(), "$.token");
    }

    private int vendidos() throws Exception {
        return JsonPath.read(mockMvc.perform(get("/api/produtos/" + CONSOLE))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), "$.totalVendidos");
    }

    private int comprarUmConsole() throws Exception {
        int consoleId = JsonPath.read(mockMvc.perform(get("/api/produtos/" + CONSOLE))
                .andReturn().getResponse().getContentAsString(), "$.id");
        int enderecoId = JsonPath.read(mockMvc.perform(post("/api/me/enderecos").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"66010-000","logradouro":"Travessa Teste","numero":"10","complemento":null,
                                 "bairro":"Campina","cidade":"Belém","uf":"PA"}"""))
                .andReturn().getResponse().getContentAsString(), "$.id");
        mockMvc.perform(post("/api/carrinho/itens").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"produtoId\":%d,\"quantidade\":1}".formatted(consoleId)))
                .andExpect(status().is2xxSuccessful());
        return JsonPath.read(mockMvc.perform(post("/api/pedidos").header("Authorization", cliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enderecoId\":%d,\"formaPagamento\":\"NA_ENTREGA\"}".formatted(enderecoId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");
    }

    @Test
    void contaAsUnidadesVendidasMenosAsDePedidosCancelados() throws Exception {
        int antes = vendidos();

        int pedidoId = comprarUmConsole();
        assertThat(vendidos()).isEqualTo(antes + 1);

        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/status").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"CANCELADO\"}"))
                .andExpect(status().isOk());
        assertThat(vendidos()).isEqualTo(antes);
    }
}
