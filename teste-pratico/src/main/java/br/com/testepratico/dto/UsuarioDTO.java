package br.com.testepratico.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UsuarioDTO {

    @NotBlank(message = "O nome é obrigatorio")
    @Size(min = 2, max = 50, message = "O nome deve ter entre 3 a 50 caracteres")
    private String nome;

    @NotBlank(message = "O email é obrigatorio")
    @Email(message = "email invalido")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    @Size(min = 6, message = "A senha deve ter pelo menos 6 caracteres")
    private String senha;
}
