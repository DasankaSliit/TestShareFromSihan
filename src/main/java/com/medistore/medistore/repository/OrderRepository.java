package com.medistore.medistore.repository;

import com.medistore.medistore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {}


