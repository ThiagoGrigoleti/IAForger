package com.iaforge.IAForger.repository;

import com.iaforge.IAForger.model.Purchase;
import com.iaforge.IAForger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    List<Purchase> findByUser(User user);

    @Query("SELECT p FROM Purchase p WHERE p.user = :user AND p.status = 'COMPLETED'")
    List<Purchase> findCompletedPurchasesByUser(@Param("user") User user);
}