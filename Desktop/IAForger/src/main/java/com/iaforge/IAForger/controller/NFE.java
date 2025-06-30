package com.iaforge.IAForger.controller;

import com.iaforge.IAForger.model.Order;
import com.iaforge.IAForger.model.OrderItem;
import com.iaforge.IAForger.model.OrderItemDAO;
import com.iaforge.IAForger.model.OrderItemDAOImpl;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.List;
import java.util.Properties;
import java.math.BigDecimal;

public class NFE {

    private OrderItemDAO orderItemDAO;

    public NFE() {
        this.orderItemDAO = new OrderItemDAOImpl();
    }

    public void emitir(Order order) {
        if (order == null || order.getUser() == null || order.getUser().getEmail() == null) {
            System.err.println("Erro: Objeto Order ou informações do usuário incompletas para emissão da NFE.");
            return;
        }

        final String remetente = "codigodeferro@gmail.com";
        final String senha = "ehrr fiay oeyg vvgj";
        final String destinatario = order.getUser().getEmail();

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

//        props.put("mail.debug", "true"); // Rastreio do processo de envio, para verificar algum erro

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(remetente, senha);
            }
        });

        try {
            Message message = new MimeMessage(session); //

            message.setFrom(new InternetAddress(remetente)); //

            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario)); //

            message.setSubject("Confirmação de Pedido #" + order.getId() + " - IAForger"); // Assunto dinâmico

            StringBuilder emailContent = new StringBuilder();
            emailContent.append("Prezado(a) ").append(order.getUser().getUsername()).append(",\n\n");
            emailContent.append("Seu pedido #").append(order.getId()).append(" foi confirmado com sucesso!\n");
            emailContent.append("Data do Pedido: ").append(order.getOrderDate()).append("\n\n");
            emailContent.append("Detalhes do Pedido:\n");
            emailContent.append("---------------------------------------------------\n");

            List<OrderItem> items = orderItemDAO.getOrderItemsByOrderId(order.getId());
            BigDecimal totalCalculated = BigDecimal.ZERO;

            for (OrderItem item : items) {
                emailContent.append(String.format("  - %s (Qtd: %d) | Preço Unit.: R$ %.2f | Total Item: R$ %.2f\n",
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPriceAtSale(),
                        item.getTotalItemPrice()));
                totalCalculated = totalCalculated.add(item.getTotalItemPrice());
            }
            emailContent.append("---------------------------------------------------\n");
            emailContent.append(String.format("Total Geral do Pedido: R$ %.2f\n\n", totalCalculated));
            emailContent.append("Agradecemos a sua compra!\n");
            emailContent.append("Equipe IAForger\n");

            message.setText(emailContent.toString());

            Transport.send(message);

            System.out.println("E-mail de confirmação de pedido enviado com sucesso para: " + destinatario);

        } catch (MessagingException e) {
            e.printStackTrace();
            System.out.println("Erro ao enviar o e-mail de confirmação: " + e.getMessage()); //
        }
    }
}