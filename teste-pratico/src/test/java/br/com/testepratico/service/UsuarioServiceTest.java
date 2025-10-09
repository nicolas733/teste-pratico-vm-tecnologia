package br.com.testepratico.service;

import br.com.testepratico.dto.UsuarioDTO;
import br.com.testepratico.dto.UsuarioEditDTO;
import br.com.testepratico.model.Usuario;
import br.com.testepratico.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
  CLASSE DE TESTE UNITÁRIO PARA UsuarioService

  Motivo: queremos validar o comportamento do serviço isoladamente,
  sem precisar de banco de dados, envio real de e-mail ou criptografia de senha real.

  Mockito permite simular (mockar) dependências, e assim testar apenas a lógica da classe.
 */
class UsuarioServiceTest {

    private UsuarioRepository usuarioRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private EmailService emailService;
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        // Criamos mocks para cada dependência da classe de serviço
        usuarioRepository = mock(UsuarioRepository.class);
        passwordEncoder = mock(BCryptPasswordEncoder.class);
        emailService = mock(EmailService.class);

        // Injetamos os mocks no serviço (injeção manual simulando o @Autowired)
        usuarioService = new UsuarioService(usuarioRepository, passwordEncoder, emailService);
    }

    /**
     TESTE 1 — CADASTRAR USUÁRIO NOVO (Caminho feliz)

     Motivo: garantir que o método "cadastrar" salva um usuário corretamente
     e chama o envio de e-mail quando não há conflitos de nome ou e-mail.
     Cenário: Usuário DTO válido, nome e e-mail inexistentes.
     */
    @Test
    void deveCadastrarUsuarioComSucesso() {
        // Arrange — prepara o cenário
        UsuarioDTO dto = new UsuarioDTO();
        dto.setNome("Nicolas");
        dto.setEmail("nicolas@email.com");
        dto.setSenha("123456");
        when(usuarioRepository.findByNome(dto.getNome())).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.getSenha())).thenReturn("senhaCriptografada");

        // Act — executa o método testado
        usuarioService.cadastrar(dto);

        // Assert — verifica os resultados
        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture()); // Verifica que o save foi chamado
        Usuario salvo = captor.getValue();

        assertEquals("Nicolas", salvo.getNome());
        assertEquals("nicolas@email.com", salvo.getEmail());
        assertEquals("senhaCriptografada", salvo.getSenhaHash());
        verify(emailService, times(1)).enviarEmail(anyString(), anyString(), anyString());
    }

    /**
      TESTE 2 — NÃO CADASTRAR SE NOME EXISTE

      Motivo: validar a regra de negócio de nomes duplicados.
      Uso de assertThrows() para garantir que exceções sejam lançadas corretamente.
      Cenário: Usuário DTO com nome já existente no repositório.
     */
    @Test
    void naoDeveCadastrarSeNomeJaExiste() {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setNome("Nicolas");
        dto.setEmail("nicolasnovo@email.com");
        dto.setSenha("123456");
        when(usuarioRepository.findByNome(dto.getNome()))
                .thenReturn(Optional.of(new Usuario()));

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.cadastrar(dto),
                "Já existe um usuário com esse nome.");
    }

    /**
      TESTE 3 — NÃO CADASTRAR SE E-MAIL EXISTE
      Motivo: validar regra de negócio de e-mails duplicados.
      Cenário: Usuário DTO com e-mail já existente no repositório.
     */
    @Test
    void naoDeveCadastrarSeEmailJaExiste() {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setNome("João");
        dto.setEmail("email@teste.com");
        dto.setSenha("123456");
        when(usuarioRepository.findByNome(dto.getNome())).thenReturn(Optional.empty());
        when(usuarioRepository.findByEmail(dto.getEmail()))
                .thenReturn(Optional.of(new Usuario()));

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.cadastrar(dto),
                "Já existe um usuário com esse e-mail.");
    }

    /**
      TESTE 4 — EDITAR USUÁRIO EXISTENTE

      Motivo: verificar que o método "editar" altera e salva corretamente um usuário.
      Cenário: Usuário existente, DTO válido para alteração de nome e senha.
     */
    @Test
    void deveEditarUsuarioExistente() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        usuario.setNome("Antigo");
        usuario.setEmail("antigo@email.com");

        UsuarioEditDTO dto = new UsuarioEditDTO();
        dto.setNome("Novo");
        dto.setSenha("novaSenha");

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode(dto.getSenha())).thenReturn("hashNovaSenha");
        when(usuarioRepository.findByNome(dto.getNome())).thenReturn(Optional.empty());

        boolean resultado = usuarioService.editar(dto, 1);

        assertTrue(resultado);
        verify(usuarioRepository, times(1)).save(usuario);
        assertEquals("Novo", usuario.getNome());
        assertEquals("hashNovaSenha", usuario.getSenhaHash());
        // e-mail deve permanecer o mesmo
        assertEquals("antigo@email.com", usuario.getEmail());

        // Verifica que o e-mail de confirmação foi enviado para o e-mail existente
        verify(emailService, times(1))
                .enviarEmail(eq("antigo@email.com"), anyString(), anyString());
    }

    /**
      TESTE 5 — NÃO EDITAR SE USUÁRIO NÃO EXISTE
      Motivo: garantir que o método retorna false e não salva se usuário não existir.
      Cenário: Usuário com ID inexistente.
    */
    @Test
    void naoDeveEditarUsuarioInexistente() {
        UsuarioEditDTO dto = new UsuarioEditDTO();
        dto.setNome("Teste");
        dto.setSenha("123456");
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());

        boolean resultado = usuarioService.editar(dto, 99);
        assertFalse(resultado);
        verify(usuarioRepository, never()).save(any());
    }
    /**
      TESTE 6 — BUSCAR POR NOME

      Motivo: garantir que busca retorna página esperada.
      Cenário: Nome pesquisado válido e página definida.
     */
    @Test
    void deveBuscarUsuariosPorNome() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        Usuario usuario = new Usuario();
        usuario.setNome("Nicolas");

        when(usuarioRepository.findByNomeContainingIgnoreCase("Nicolas", pageRequest))
                .thenReturn(new PageImpl<>(List.of(usuario)));

        Page<Usuario> resultado = usuarioService.buscarPorNome("Nicolas", pageRequest);
        assertEquals(1, resultado.getTotalElements());
    }

    /**
      TESTE 7 — BUSCAR POR ID EXISTENTE
      Motivo: garantir que buscar por ID retorna o usuário correto quando existe.
      Cenário: ID de usuário existente.
     */
    @Test
    void deveBuscarUsuarioPorId() {
        Usuario usuario = new Usuario();
        usuario.setId(1);
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));

        Usuario resultado = usuarioService.buscarUsuarioPorId(1);
        assertEquals(1, resultado.getId());
    }

    /**
      TESTE 8 — LANÇAR ERRO SE ID NÃO EXISTE
      Motivo: garantir que buscar por ID inexistente lança exceção adequada.
      Cenário: ID de usuário inexistente.
     */
    @Test
    void deveLancarExcecaoSeIdNaoExiste() {
        when(usuarioRepository.findById(5)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.buscarUsuarioPorId(5),
                "Usuário não encontrado com o ID: 5");
    }

    /**
      TESTE 9 — EXCLUIR USUÁRIO EXISTENTE
      Motivo: verificar que excluir remove usuário do repositório corretamente.
      Cenário: Usuário com ID existente.
     */
    @Test
    void deveExcluirUsuarioExistente() {
        Usuario usuario = new Usuario();
        usuario.setId(10);
        when(usuarioRepository.findById(10)).thenReturn(Optional.of(usuario));

        usuarioService.excluir(10);


        verify(usuarioRepository, times(1)).delete(usuario);
    }

    /**
      TESTE 10 — NÃO EXCLUIR USUÁRIO INEXISTENTE
      Motivo: garantir que tentar excluir usuário inexistente lança exceção.
      Cenário: Usuário com ID inexistente.
     */
    @Test
    void deveLancarErroAoExcluirUsuarioInexistente() {
        when(usuarioRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.excluir(10),
                "Não existe usuario com esse id para excluir.");
    }
}
