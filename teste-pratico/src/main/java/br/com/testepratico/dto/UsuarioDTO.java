package br.com.testepratico.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UsuarioDTO {

    @NotEmpty(message = "O nome é obrigatorio")
    @Pattern(regexp = "^[A-Za-zÀ-ÖØ-öø-ÿ ]+$", message = "O nome deve conter apenas letras e espaços.")
    @Size(min = 2, max = 50, message = "O nome deve ter entre 3 a 50 caracteres")
    private String nome;

    @NotEmpty(message = "O email é obrigatorio")
    @Email(message = "email invalido")
    private String email;

    @NotEmpty(message = "A senha é obrigatória")
    @Size(min = 6, message = "A senha deve ter pelo menos 6 caracteres")
    private String senha;
}
