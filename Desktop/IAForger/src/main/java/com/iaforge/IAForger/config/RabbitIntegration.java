import com.iaforge.IAForger.model.Purchase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import javax.naming.Binding;
import java.util.Queue;

// Configuração
@Configuration
public class RabbitMQConfig {
    public static final String PURCHASE_QUEUE = "purchase_queue";
    public static final String PURCHASE_EXCHANGE = "purchase_exchange";
    public static final String ROUTING_KEY = "purchase_routing_key";

    @Bean
    public Queue queue() {
        return new Queue(PURCHASE_QUEUE);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(PURCHASE_EXCHANGE);
    }

    @Bean
    public Binding binding(Queue queue, TopicExchange exchange) {
        return BindingBuilder
                .bind(queue)
                .to(exchange)
                .with(ROUTING_KEY);
    }
}

// Producer
@Component

public class RabbitMQProducer {
    private final RabbitTemplate rabbitTemplate;

    public void sendPurchaseConfirmation(Purchase purchase) {
        PurchaseMessage message = PurchaseMessage.builder()
                .purchaseId(purchase.getId())
                .userEmail(purchase.getUser().getEmail())
                .productName(purchase.getProduct().getName())
                .amount(purchase.getAmountPaid())
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PURCHASE_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                message
        );
    }
}