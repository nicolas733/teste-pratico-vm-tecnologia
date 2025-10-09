package br.com.testepratico.service;

import br.com.testepratico.dto.UsuarioDTO;
import br.com.testepratico.dto.UsuarioEditDTO;
import br.com.testepratico.model.Usuario;
import br.com.testepratico.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Optional;

/**
 * Serviço responsável por gerenciar operações de usuários.

 * Funcionalidades: Cadastro de usuários, edição de usuários existentes,
 * consulta de usuários (por nome ou ID),
 * exclusão de usuários e envio de e-mails de notificação
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final EmailService emailService;

    // Construtor recebe todas as dependências necessárias
    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository,
                          BCryptPasswordEncoder passwordEncoder,
                          EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /**
     * Cadastra um novo usuário.
     *
     * Regras:
     * - Nome e e-mail devem ser únicos.
     * - A senha é codificada usando BCrypt.
     * - Um e-mail de confirmação é enviado após o cadastro.
     *
     * Possíveis exceções:
     * - IllegalArgumentException se o nome ou e-mail já existir.
     */
    public void cadastrar(UsuarioDTO usuarioDTO) {
        if (usuarioRepository.findByNome(usuarioDTO.getNome().trim()).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com esse nome.");
        }

        if (usuarioRepository.findByEmail(usuarioDTO.getEmail().trim()).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com esse e-mail.");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(usuarioDTO.getNome().trim());
        usuario.setEmail(usuarioDTO.getEmail().trim());
        usuario.setSenhaHash(passwordEncoder.encode(usuarioDTO.getSenha()));

        usuarioRepository.save(usuario);
        // Enviar e-mail
        String destinatario = usuario.getEmail().trim();
        String assunto = "Cadastro feito com sucesso!";
        String mensagem = "Olá, " + usuario.getNome().trim() + "!\n\n" +
                "Seu cadastro foi realizado com sucesso.\n" +
                "Com o seu e-mail: " + usuario.getEmail().trim() + "\n\n";

        emailService.enviarEmail(destinatario, assunto, mensagem);
    }

    /**
     * Atualiza os dados de um usuário existente.
     *
     * Regras:
     * - Procura o usuário pelo ID.
     * - Atualiza nome e senha (com hash).
     * - Não permite atualizar o email.
     * - Envia e-mail de confirmação da alteração.
     *
     * @param usuarioEditDTO Objeto com os novos dados.
     * @param id ID do usuário a ser atualizado.
     * @return true se o usuário foi atualizado, false se não encontrado.
     */
    public boolean editar(UsuarioEditDTO usuarioEditDTO, int id) {
        if (usuarioRepository.findByNome(usuarioEditDTO.getNome()).isPresent()) {
            throw new IllegalArgumentException("Já existe um usuário com esse nome.");
        }

        Optional<Usuario> usuarioOptional = usuarioRepository.findById(id);
        if (usuarioOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();
            usuario.setNome(usuarioEditDTO.getNome());
            usuario.setSenhaHash(passwordEncoder.encode(usuarioEditDTO.getSenha()));

            usuarioRepository.save(usuario);

            String destinatario = usuario.getEmail();
            String assunto = "Cadastro editado com sucesso!";
            String mensagem = "Olá, " + usuario.getNome() + "!\n\n" +
                    "Seu cadastro foi editado com sucesso.\n" +
                    "Com o seu e-mail: " + usuario.getEmail() + "\n\n";

            emailService.enviarEmail(destinatario, assunto, mensagem);

            return true;
        } else {
            return false;
        }
    }

    /**
     * Busca usuários por qualquer parte do nome com suporte a paginação.
     *
     * @param nome Nome (ou parte do nome) para filtrar. Se nulo ou em branco, retorna todos.
     * @param paginacao Objeto Pageable para controlar página e tamanho da página.
     * @return Page<Usuario> contendo os usuários encontrados.
     *
     */
    public Page<Usuario> buscarPorNome(String nome, Pageable paginacao) {
        if (nome == null || nome.isBlank()) {
            return usuarioRepository.findAll(paginacao);
        }
        return usuarioRepository.findByNomeContainingIgnoreCase(nome.trim(), paginacao);
    }

    /**
     * Busca um usuário pelo ID.
     *
     * @param id ID do usuário.
     * @return Usuário encontrado.
     * @throws IllegalArgumentException se o usuário não existir.
     *
     * Possível retorno de erro JSON via GlobalExceptionHandler:
     * {
     *   "mensagem": "Usuário não encontrado com o ID: 10"
     * }
     */
    public Usuario buscarUsuarioPorId(int id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com o ID: " + id));
    }

    /**
     * Exclui um usuário pelo ID.
     *
     * @param id ID do usuário a ser excluído.
     * @return true se a exclusão foi realizada com sucesso.
     * @throws IllegalArgumentException se o usuário não existir.
     *
     * Possível retorno de erro JSON via GlobalExceptionHandler:
     * {
     *   "mensagem": "Não existe usuario com esse id para excluir."
     * }
     */
    public void excluir(@RequestParam int id) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(id);
        if (usuarioOptional.isPresent()) {
            usuarioRepository.delete(usuarioOptional.get());
        } else {
            throw new IllegalArgumentException("Não existe usuario com esse id para excluir.");
        }
    }
}
