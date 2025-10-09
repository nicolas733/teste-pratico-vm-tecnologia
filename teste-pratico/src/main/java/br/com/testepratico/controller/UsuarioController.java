package br.com.testepratico.controller;

import br.com.testepratico.dto.UsuarioDTO;
import br.com.testepratico.dto.UsuarioEditDTO;
import br.com.testepratico.model.Usuario;
import br.com.testepratico.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST responsável por gerenciar os Usuarios (usuario).
 * Permite operações de CRUD: listar, buscar, criar, atualizar e deletar.
 */
@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    public UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
      Endpoint para cadastrar um novo usuário.

      Metodo HTTP: POST usado para criar um novo usuario no servidor.

      @param usuarioDTO Objeto com os dados do usuário a ser cadastrado.
      @return ResponseEntity com status 201 CREATED e mensagem de sucesso.
     */
    @PostMapping("/cadastrar")
    public ResponseEntity<String> cadastrarUsuario(@Valid @RequestBody UsuarioDTO usuarioDTO) {
        usuarioService.cadastrar(usuarioDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body("Usuário cadastrado com sucesso!");
    }

    /**
      Endpoint para atualizar os dados de um usuário existente.

      Método HTTP: PUT para atualizar recursos existentes.

      @param id ID do usuário a ser atualizado.
      @param usuarioEditDTO Objeto com os dados atualizados do usuário.
      @return ResponseEntity com status 200 OK.
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> atualizarUsuario(@PathVariable Integer id,@Valid @RequestBody UsuarioEditDTO usuarioEditDTO) {
        boolean atualizado = usuarioService.editar(usuarioEditDTO, id);
        if (atualizado) {
            return ResponseEntity.ok("Usuário editado com sucesso!");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado para atualização.");
        }
    }

    /**
      Endpoint para listar usuários por nome com paginação.

      Método HTTP: GET para consultar recursos sem alterar o estado do servidor.

      @param nome Nome (ou parte do nome) do usuário para filtrar.
      @param pagina Número da página (default 0).
      @param tamanhoPagina Quantidade de registros por página (default 10).
      @return Page<Usuario> contendo os usuários encontrados.
     */
    @GetMapping
    public Page<Usuario> listarUsuarios(
            @RequestParam String nome,
            @RequestParam(defaultValue = "0") Integer pagina,
            @RequestParam(defaultValue = "10") Integer tamanhoPagina
    ) {
        return usuarioService.buscarPorNome(nome, PageRequest.of(pagina, tamanhoPagina));

    }

    /**
      Endpoint para buscar um usuário pelo seu ID.

      Método HTTP: GET, para consultar um recurso específico.

      @param id ID do usuário a ser buscado.
      @return ResponseEntity com status 200 OK e o usuário encontrado,
              ou 404 NOT FOUND se o usuário não existir.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarUsuarioPorId(@PathVariable int id) {
        try {
            Usuario usuario = usuarioService.buscarUsuarioPorId(id);
            return ResponseEntity.ok(usuario);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
      Endpoint para excluir um usuário pelo seu ID.

      Método HTTP: DELETE, para remover recursos existentes.

      @param id ID do usuário a ser excluído.
      @return boolean indicando se a exclusão foi bem-sucedida.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> excluirUsuario(@PathVariable int id) {
        try {
            usuarioService.excluir(id);
            return ResponseEntity.ok("Usuário excluido com sucesso.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
