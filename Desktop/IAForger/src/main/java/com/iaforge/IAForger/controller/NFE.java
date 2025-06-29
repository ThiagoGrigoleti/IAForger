package com.iaforge.IAForger.controller;

import java.util.Properties;
import jakarta.mail.*;
import jakarta.mail.internet.*;


public class NFE {

    public void emitir() {
        final String remetente = "codigodeferro@gmail.com"; // Seu endereço de e-mail
        final String senha = "ehrr fiay oeyg vvgj"; // A senha do seu e-mail ou senha de aplicativo
        final String destinatario = " ";// E-mail do destinatário

        // Configurações do servidor SMTP (Exemplo para Gmail)
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com"); // Host do servidor SMTP
        props.put("mail.smtp.port", "587"); // Porta SMTP (587 para TLS, 465 para SSL)
        props.put("mail.smtp.auth", "true"); // Requer autenticação
        props.put("mail.smtp.starttls.enable", "true");

//      Rastreio do processo de envio, para verificar algum erro ->
      props.put("mail.debug", "true");

        // Cria uma sessão com autenticação
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(remetente, senha);
            }
        });

        try {
            // Cria um objeto MimeMessage
            Message message = new MimeMessage(session);

            // Define o remetente
            message.setFrom(new InternetAddress(remetente));

            // Define o destinatário(s)
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));

            // Define o assunto do e-mail
            message.setSubject("Pagamento comfirmado com sucesso!");

            // Define o corpo do e-mail
            message.setText("Compra no valor de R$ 6000,00 aprovada em nossa loja! Agradecemos pela confiança, seu pedido será entregue em aproximadamente 10 dias.");

            // Envia o e-mail
            Transport.send(message);

            System.out.println("E-mail enviado com sucesso!");

        } catch (MessagingException e) {
            e.printStackTrace();
            System.out.println("Erro ao enviar o e-mail: " + e.getMessage());
        }
    }
}
//      public static void main(String[] args) {
//
//        final String remetente = "codigodeferro@gmail.com"; // Seu endereço de e-mail
//        final String senha = "ehrr fiay oeyg vvgj"; // A senha do seu e-mail ou senha de aplicativo
//        final String destinatario = "qualquer email...";// E-mail do destinatário
//
//        // Configurações do servidor SMTP (Exemplo para Gmail)
//        Properties props = new Properties();
//        props.put("mail.smtp.host", "smtp.gmail.com"); // Host do servidor SMTP
//        props.put("mail.smtp.port", "587"); // Porta SMTP (587 para TLS, 465 para SSL)
//        props.put("mail.smtp.auth", "true"); // Requer autenticação
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.debug", "true");// Habilita TLS
//
//        // Cria uma sessão com autenticação
//        Session session = Session.getInstance(props, new Authenticator() {
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(remetente, senha);
//            }
//        });
//
//        try {
//            // Cria um objeto MimeMessage
//            Message message = new MimeMessage(session);
//
//            // Define o remetente
//            message.setFrom(new InternetAddress(remetente));
//
//            // Define o destinatário(s)
//            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
//
//            // Define o assunto do e-mail
//            message.setSubject("Assunto do seu e-mail");
//
//            // Define o corpo do e-mail
//            message.setText("Este é o corpo do seu e-mail enviado via JavaMail.");
//
//            // Envia o e-mail
//            Transport.send(message);
//
//            System.out.println("E-mail enviado com sucesso!");
//
//        } catch (MessagingException e) {
//            e.printStackTrace();
//            System.out.println("Erro ao enviar o e-mail: " + e.getMessage());
//        }
//    }
