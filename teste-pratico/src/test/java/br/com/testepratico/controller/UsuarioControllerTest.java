package br.com.testepratico.controller;

import br.com.testepratico.dto.UsuarioDTO;
import br.com.testepratico.dto.UsuarioEditDTO;
import br.com.testepratico.model.Usuario;
import br.com.testepratico.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * CLASSE DE TESTE UNITÁRIO PARA UsuarioController
 *
 * Motivo geral: Validar o comportamento do controller de forma isolada,
 * simulando a camada de serviço (UsuarioService) com Mockito, sem depender
 * de banco de dados ou lógica de negócio real.
 */
class UsuarioControllerTest {

    private UsuarioService usuarioService;
    private UsuarioController usuarioController;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        usuarioController = new UsuarioController(usuarioService);
    }

    /**
     * TESTE 1 — Cadastrar usuário com sucesso
     *
     * Motivo: Garantir que o endpoint POST /usuario/cadastrar retorna status 201
     * e mensagem de sucesso quando o serviço executa corretamente.
     *
     * Cenário: Usuário DTO válido, sem conflitos de nome ou e-mail.
     */
    @Test
    void deveCadastrarUsuarioComSucesso() {
        UsuarioDTO dto = new UsuarioDTO();
        doNothing().when(usuarioService).cadastrar(dto);

        ResponseEntity<?> response = usuarioController.cadastrarUsuario(dto);

        assertEquals(201, response.getStatusCodeValue());
        assertEquals("Usuário cadastrado com sucesso!", response.getBody());
    }

    /**
     * TESTE 2 — Atualizar usuário com sucesso
     *
     * Motivo: Garantir que o endpoint PUT /usuario/{id} retorna status 201
     * e mensagem de sucesso quando o serviço edita corretamente o usuário.
     *
     * Cenário: Usuário existente, DTO válido.
     */
    @Test
    void deveAtualizarUsuarioComSucesso() {
        UsuarioEditDTO dto = new UsuarioEditDTO();
        when(usuarioService.editar(any(UsuarioEditDTO.class), eq(1))).thenReturn(true);

        ResponseEntity<?> response = usuarioController.atualizarUsuario(1, dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Usuário editado com sucesso!", response.getBody());
    }


    /**
     * TESTE 3 — Listar usuários com paginação
     *
     * Motivo: Verificar que GET /usuario retorna uma página de usuários
     * corretamente conforme parâmetros de pesquisa e paginação.
     *
     * Cenário: Nome pesquisado válido, página e tamanho definidos.
     */
    @Test
    void deveListarUsuarios() {
        Page<Usuario> page = new PageImpl<>(List.of(new Usuario()));
        when(usuarioService.buscarPorNome("joao", PageRequest.of(0, 10))).thenReturn(page);

        Page<Usuario> resultado = usuarioController.listarUsuarios("joao", 0, 10);

        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
    }

    /**
     * TESTE 4 — Buscar usuário por ID existente
     *
     * Motivo: Garantir que GET /usuario/{id} retorna status 200 e o objeto usuário correto.
     *
     * Cenário: ID de usuário existente.
     */
    @Test
    void deveBuscarUsuarioPorIdComSucesso() {
        Usuario usuario = new Usuario();
        usuario.setId(5);
        when(usuarioService.buscarUsuarioPorId(5)).thenReturn(usuario);

        ResponseEntity<?> response = usuarioController.buscarUsuarioPorId(5);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(usuario, response.getBody());
    }

    /**
     * TESTE 5 — Retornar NotFound se usuário não existir
     *
     * Motivo: Verificar que GET /usuario/{id} retorna status 404 e mensagem de erro
     * apropriada quando o usuário não existe.
     *
     * Cenário: ID de usuário inexistente.
     */
    @Test
    void deveRetornarNotFoundSeUsuarioNaoExistir() {
        when(usuarioService.buscarUsuarioPorId(99)).thenThrow(new IllegalArgumentException("Usuário não encontrado com o ID: 99"));

        ResponseEntity<?> response = usuarioController.buscarUsuarioPorId(99);

        assertEquals(404, response.getStatusCodeValue());
        assertEquals("Usuário não encontrado com o ID: 99", response.getBody());
    }

    /**
     * TESTE 6 — Excluir usuário
     *
     * Motivo: Garantir que DELETE /usuario/{id} retorna true quando o usuário é removido
     * corretamente pelo serviço.
     *
     * Cenário: ID de usuário existente.
     */
    @Test
    void deveExcluirUsuario() {
        // Simula o comportamento do service (não faz nada, apenas não lança exceção)
        doNothing().when(usuarioService).excluir(10);

        // Chama o controller
        ResponseEntity<String> resposta = usuarioController.excluirUsuario(10);

        // Verifica o status HTTP e a mensagem retornada
        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertEquals("Usuário excluido com sucesso.", resposta.getBody());

        // Verifica que o método do service foi chamado exatamente uma vez
        verify(usuarioService, times(1)).excluir(10);
    }
}
