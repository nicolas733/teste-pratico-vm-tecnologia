package br.com.testepratico.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CLASSE DE TESTE UNITÁRIO PARA EmailService
 *
 * Motivo geral: Validar o comportamento do serviço de envio de e-mail sem depender
 * de um servidor real de e-mail. Como a implementação atual apenas imprime a mensagem
 * no console, o teste garante que o método pode ser executado sem lançar exceções.
 */
class EmailServiceTest {

    /**
     * TESTE — Enviar e-mail
     *
     * Motivo: Verificar que o método enviarEmail() executa sem lançar exceções,
     * mesmo que a implementação apenas imprima a mensagem no console.
     *
     * Cenário: Envio de e-mail para endereço válido com assunto e mensagem.
     */
    @Test
    void deveImprimirMensagemDeEnvioDeEmail() {
        EmailService emailService = new EmailService();
        assertDoesNotThrow(() ->
                emailService.enviarEmail("teste@email.com", "Assunto", "Mensagem"));
    }
}
