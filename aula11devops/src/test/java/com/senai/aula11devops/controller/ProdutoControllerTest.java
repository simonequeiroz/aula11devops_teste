package com.senai.aula11devops.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Teste 1 - Listar produtos
    @Test
    void testarListarProdutos() throws Exception {

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].nome").value("Notebook"))
                .andExpect(jsonPath("$[1].nome").value("Mouse"))
                .andExpect(jsonPath("$[2].nome").value("Teclado"));
    }

    // Teste 2 - Cadastrar produto
    @Test
    @DirtiesContext // recria o contexto depois, para o produto novo não afetar outros testes
    void testarCadastrarProduto() throws Exception {

        String produto = """
            {
                "id": 4,
                "nome": "Monitor",
                "preco": 1200
            }
            """;

        mockMvc.perform(post("/produtos")
                .contentType("application/json")
                .content(produto))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nome").value("Monitor"))
                .andExpect(jsonPath("$.preco").value(1200));
    }

    // Teste 3 - Buscar produto inexistente
    @Test
    void testarProdutoInexistente() throws Exception {

        mockMvc.perform(get("/produtos/99"))
                .andExpect(status().isNotFound());
    }

    // Teste 4 - Buscar produto existente
    @Test
    void testarBuscarProdutoExistente() throws Exception {

        mockMvc.perform(get("/produtos/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mouse"));
    }

    // Teste 5 - Cadastrar produto com ID duplicado
    @Test
    void testarCadastrarProdutoDuplicado() throws Exception {

        String produto = """
            {
                "id": 1,
                "nome": "Outro Notebook",
                "preco": 3500
            }
            """;

        mockMvc.perform(post("/produtos")
                .contentType("application/json")
                .content(produto))
                .andExpect(status().isConflict());
    }
}
