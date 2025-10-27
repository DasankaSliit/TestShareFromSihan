package com.medistore.medistore.repository;

import com.medistore.medistore.model.RefundOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RefundOrderRepository extends JpaRepository<RefundOrder, Long> {
    List<RefundOrder> findAllByOrderByCreatedAtDesc();
}
