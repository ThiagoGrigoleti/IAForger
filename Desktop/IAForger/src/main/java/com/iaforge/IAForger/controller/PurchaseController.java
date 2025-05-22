import com.iaforge.IAForger.DTO.PurchaseResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/purchases")

public class PurchaseController {
    private final PurchaseService purchaseService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PurchaseResponse> createPurchase(
            @RequestBody @Valid PurchaseRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        PurchaseResponse response = purchaseService.createPurchase(
                request,
                userDetails.getUsername()
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<PurchaseResponse>> getPurchaseHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        // Implementação similar
    }
}