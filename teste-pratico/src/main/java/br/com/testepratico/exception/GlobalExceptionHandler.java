package br.com.testepratico.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     Trata erros de validação do @Valid

     Como, por exemplo, cadastrar um e-mail invalido

     @param ex A exceção gerada pela validação.
     @return ResponseEntity contendo um Map com os campos inválidos e suas mensagens.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(erro -> {
            String campoNome = ((FieldError) erro).getField();
            String mensagemErro = erro.getDefaultMessage();
            erros.put(campoNome, mensagemErro);
        });

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erros);
    }

    /**
      Trata exceções do tipo IllegalArgumentException lançadas manualmente nos serviços,
      geralmente para indicar erros de lógica ou regras de negócio.
      Como, por exemplo, tentar cadastrar um nome ou e-mail que ja foi cadastrado antes

      @param ex A exceção lançada pelo serviço.
      @return ResponseEntity com status 400 BAD REQUEST e JSON contendo a mensagem do erro.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(IllegalArgumentException ex) {
        // Retorna uma resposta JSON com a chave "mensagem"
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("{\"mensagem\":\"" + ex.getMessage() + "\"}");
    }
}
