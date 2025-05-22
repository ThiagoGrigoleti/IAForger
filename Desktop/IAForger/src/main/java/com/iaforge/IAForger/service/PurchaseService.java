import com.iaforge.IAForger.DTO.PurchaseRequest;
import com.iaforge.IAForger.DTO.PurchaseResponse;
import com.iaforge.IAForger.model.Purchase;

@Service
@RequiredArgsConstructor
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final ProductService productService;
    private final UserService userService;
    private final RabbitMQProducer rabbitMQProducer;

    @Transactional
    public PurchaseResponse createPurchase(PurchaseRequest request, String username) {
        User user = userService.findByUsername(username);
        Product product = productService.getProductById(request.getProductId());

        // Simulação de integração com gateway de pagamento
        String transactionId = simulatePaymentProcessing(request);

        Purchase purchase = Purchase.builder()
                .user(user)
                .product(product)
                .purchaseDate(LocalDateTime.now())
                .status(PurchaseStatus.COMPLETED)
                .transactionId(transactionId)
                .amountPaid(product.getPrice())
                .build();

        Purchase savedPurchase = purchaseRepository.save(purchase);

        // Envia mensagem para RabbitMQ
        rabbitMQProducer.sendPurchaseConfirmation(savedPurchase);

        return mapToResponse(savedPurchase);
    }

    private String simulatePaymentProcessing(PurchaseRequest request) {
        // Integração real viria aqui (ex: Stripe, PayPal)
        return "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private PurchaseResponse mapToResponse(Purchase purchase) {
        return PurchaseResponse.builder()
                .id(purchase.getId())
                .productName(purchase.getProduct().getName())
                .userEmail(purchase.getUser().getEmail())
                .purchaseDate(purchase.getPurchaseDate())
                .status(purchase.getStatus().name())
                .transactionId(purchase.getTransactionId())
                .amountPaid(purchase.getAmountPaid())
                .downloadUrl(purchase.getProduct().getFileUrl())
                .build();
    }
}

