public interface PurchaseService {
    PurchaseResponseDTO processPurchase(PurchaseRequestDTO request, String username)
            throws InsufficientBalanceException, ResourceNotFoundException;

    List<PurchaseResponseDTO> getUserPurchaseHistory(String username);
}