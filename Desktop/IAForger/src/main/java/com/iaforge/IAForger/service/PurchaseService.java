package com.iaforge.IAForger.service;

import com.iaforge.IAForger.DTO.Purchase.PurchaseRequestDTO;
import com.iaforge.IAForger.DTO.Purchase.PurchaseResponseDTO;
import com.iaforge.IAForger.exception.InsufficientFundsException;
import com.iaforge.IAForger.exception.*;
import com.iaforge.IAForger.model.Product;
import com.iaforge.IAForger.model.Purchase;
import com.iaforge.IAForger.model.User;
import com.iaforge.IAForger.model.UserRole;
import com.iaforge.IAForger.repository.ProductRepository;
import com.iaforge.IAForger.repository.PurchaseRepository;
import com.iaforge.IAForger.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final RabbitMQService rabbitMQService;

    @Autowired
    public PurchaseService(PurchaseRepository purchaseRepository,
                           UserRepository userRepository,
                           ProductRepository productRepository,
                           RabbitMQService rabbitMQService) {
        this.purchaseRepository = purchaseRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.rabbitMQService = rabbitMQService;
    }

    @Transactional
    public PurchaseResponseDTO processPurchase(PurchaseRequestDTO requestDTO, String username) {
        // Buscar usuário
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        // Buscar produto
        Product product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado"));

        // Verificar saldo
        if (user.getBalance() < product.getPrice()) {
            throw new InsufficientBalanceException("Saldo insuficiente para esta compra");
        }

        // Verificar se o produto pertence ao próprio usuário (vendedor não pode comprar seu próprio produto)
        if (product.getOwner().equals(user)) {
            throw new AccessDeniedException("Você não pode comprar seu próprio produto");
        }

        // Atualizar saldo do usuário
        user.setBalance(user.getBalance() - product.getPrice());
        userRepository.save(user);

        // Atualizar saldo do vendedor
        User seller = product.getOwner();
        seller.setBalance(seller.getBalance() + product.getPrice());
        userRepository.save(seller);

        // Criar registro de compra
        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setProduct(product);
        purchase.setTransactionId(UUID.randomUUID().toString());
        purchase.setPurchaseDate(LocalDateTime.now());
        purchase = purchaseRepository.save(purchase);

        // Gerar URL de download temporária
        String downloadUrl = generateDownloadUrl(product.getId(), user.getId());

        // Enviar notificação via RabbitMQ
        rabbitMQService.sendPurchaseNotification(
                user.getEmail(),
                product.getName(),
                product.getPrice(),
                downloadUrl
        );

        return buildPurchaseResponse(purchase, downloadUrl, user.getBalance());
    }

    public List<PurchaseResponseDTO> getPurchaseHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        return purchaseRepository.findByUser(user).stream()
                .map(purchase -> buildPurchaseResponse(
                        purchase,
                        generateDownloadUrl(purchase.getProduct().getId(), user.getId()),
                        null
                ))
                .collect(Collectors.toList());
    }

    private String generateDownloadUrl(Long productId, Long userId) {
        // Gera URL com token temporário (expira em 72h)
        String token = UUID.randomUUID().toString();
        return "https://api.aistore.com/download/" + productId + "?user=" + userId + "&token=" + token;
    }

    private PurchaseResponseDTO buildPurchaseResponse(Purchase purchase, String downloadUrl, Double currentBalance) {
        return PurchaseResponseDTO.success(
                purchase.getTransactionId(),
                purchase.getProduct().getName(),
                purchase.getProduct().getPrice(),
                downloadUrl,
                currentBalance
        );
    }

    // Método para vendedores verificarem vendas
    public List<PurchaseResponseDTO> getSalesHistory(String username) {
        User seller = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        // Garantir que é vendedor
        if (!seller.getRoles().contains(UserRole.SELLER)) {
            throw new AccessDeniedException("Apenas vendedores podem acessar este histórico");
        }

        return purchaseRepository.findByProductOwner(seller).stream()
                .map(purchase -> {
                    String downloadUrl = generateDownloadUrl(
                            purchase.getProduct().getId(),
                            purchase.getUser().getId()
                    );
                    return buildPurchaseResponse(purchase, downloadUrl, null);
                })
                .collect(Collectors.toList());
    }
}