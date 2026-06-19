package com.resumecommerce.repository;

import com.resumecommerce.domain.Cart;
import com.resumecommerce.domain.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findByUser(User user);
}
