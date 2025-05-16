import com.iaforge.IAForger.model.Purchase;
import com.iaforge.IAForger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    List<Purchase> findByUser(User user);

    @Query("SELECT p FROM Purchase p WHERE p.user = :user AND p.status = 'COMPLETED'")
    List<Purchase> findCompletedPurchasesByUser(@Param("user") User user);
}