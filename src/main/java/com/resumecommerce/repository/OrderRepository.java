package com.resumecommerce.repository;

import com.resumecommerce.domain.Order;
import com.resumecommerce.domain.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    Optional<Order> findByOrderNumberAndUser(String orderNumber, User user);
}
