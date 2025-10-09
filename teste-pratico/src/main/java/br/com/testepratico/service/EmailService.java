package br.com.testepratico.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    /**
     * Método responsável por simular envio de e-mails.
     *
     * @param destinatario O endereço de e-mail do destinatário.
     * @param assunto O assunto do e-mail.
     * @param mensagem O conteúdo do e-mail em texto simples.
     */
    public void enviarEmail(String destinatario, String assunto, String mensagem) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(destinatario);
        mail.setSubject(assunto);
        mail.setText(mensagem);
        //simula o envio e exibe mensagem no console
        System.out.println("E-mail enviado com sucesso");
    }
}
