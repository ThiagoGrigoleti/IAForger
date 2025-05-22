import com.iaforge.IAForger.DTO.Purchase.PurchaseRequestDTO;
import com.iaforge.IAForger.model.Purchase;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.repository.ProductRepository;
import com.iaforge.IAForger.repository.PurchaseRepository;
import com.iaforge.IAForger.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.stereotype.Service;

import javax.naming.InsufficientResourcesException;
import java.time.LocalDateTime;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PurchaseRepository purchaseRepository;

    public PurchaseServiceImpl(
            UserRepository userRepository,
            ProductRepository productRepository,
            PurchaseRepository purchaseRepository
    ) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    @Transactional
    public PurchaseResponseDTO processPurchase(@NotNull PurchaseRequestDTO request, String username)
            throws InsufficientBalanceException, ResourceNotFoundException, InsufficientResourcesException {

        User user = userRepository.findById(user.getId())
                .orElseThrow(() -> new ConfigDataResourceNotFoundException("Usuário não encontrado"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ConfigDataResourceNotFoundException("Produto não encontrado"));

        if(user.getBalance() < product.getPrice()) {
            throw new InsufficientResourcesException("Saldo insuficiente");
        }

        // Atualiza saldo
        user.setBalance(user.getBalance() - product.getPrice());
        userRepository.save(user);

        // Registra a compra
        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setProduct(product);
        purchase.setPurchaseDate(LocalDateTime.now());
        purchaseRepository.save(purchase);

        return new PurchaseResponseDTO(
                "Compra realizada com sucesso",
                product.getName(),
                product.getPrice()
        );
    }

    @Override
    public List<PurchaseResponseDTO> getUserPurchaseHistory(String username) {
        return purchaseRepository.findByUserUsername(username)
                .stream()
                .map(p -> new PurchaseResponseDTO(
                        "Compra #" + p.getId(),
                        p.getProduct().getName(),
                        p.getProduct().getPrice()
                ))
                .toList();
    }
}