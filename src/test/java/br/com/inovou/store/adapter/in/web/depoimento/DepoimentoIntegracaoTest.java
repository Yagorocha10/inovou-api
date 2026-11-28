package br.com.inovou.store.adapter.in.web.depoimento;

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

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class DepoimentoIntegracaoTest {

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mockMvc;
    private String admin;
    private String marca;

    @BeforeEach
    void setUp() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        String sessao = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@inovoustore.local\",\"senha\":\"admin12345\"}"))
                .andReturn().getResponse().getContentAsString();
        admin = "Bearer " + JsonPath.read(sessao, "$.token");
        marca = UUID.randomUUID().toString().substring(0, 8);
    }

    private String corpo(String texto, boolean ativo) {
        return """
                {"autor":"Ana P.","produto":"Fone Bluetooth","nota":5,"texto":"%s","ativo":%s}"""
                .formatted(texto, ativo);
    }

    private ResultActions criar(String corpo) throws Exception {
        return mockMvc.perform(post("/api/admin/depoimentos").header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    @Test
    void soOsDepoimentosAtivosAparecemNaLoja() throws Exception {
        String publicado = "Chegou rápido " + marca;
        String oculto = "Rascunho " + marca;
        criar(corpo(publicado, true))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.autor").value("Ana P."))
                .andExpect(jsonPath("$.criadoEm").exists());
        criar(corpo(oculto, false)).andExpect(status().isCreated());

        mockMvc.perform(get("/api/depoimentos").param("limite", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].texto", hasItem(publicado)))
                .andExpect(jsonPath("$[*].texto", not(hasItem(oculto))))
                .andExpect(jsonPath("$[0].id").doesNotExist());

        mockMvc.perform(get("/api/admin/depoimentos").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].texto", hasItem(oculto)));
    }

    @Test
    void adminEditaERemoveUmDepoimento() throws Exception {
        String criado = criar(corpo("Bom " + marca, true)).andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(criado, "$.id");

        mockMvc.perform(put("/api/admin/depoimentos/" + id).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo("Muito bom " + marca, false)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.texto").value("Muito bom " + marca))
                .andExpect(jsonPath("$.ativo").value(false));

        mockMvc.perform(delete("/api/admin/depoimentos/" + id).header("Authorization", admin))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/admin/depoimentos/" + id).header("Authorization", admin))
                .andExpect(status().isNotFound());
    }

    @Test
    void dadosInvalidosSaoRecusados() throws Exception {
        criar("""
                {"autor":"","produto":null,"nota":7,"texto":"","ativo":true}""")
                .andExpect(status().isBadRequest());
    }

    @Test
    void soOAdminCadastraDepoimentos() throws Exception {
        mockMvc.perform(post("/api/admin/depoimentos").contentType(MediaType.APPLICATION_JSON)
                        .content(corpo("Sem login " + marca, true)))
                .andExpect(status().isUnauthorized());
    }
}
