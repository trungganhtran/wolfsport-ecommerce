package com.wolfsport.wolfsport.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.wolfsport.wolfsport.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser_UserIdOrderByOrderIdDesc(Long userId);

    @EntityGraph(attributePaths = { "items", "user" })
    Optional<Order> findDetailByOrderId(Long orderId);

    @EntityGraph(attributePaths = "user")
    Page<Order> findAllBy(Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<Order> findByStatus(String status, Pageable pageable);

    // ----- Dùng cho Dashboard -----
    long countByStatus(String status);

    @Query("select coalesce(sum(o.totalAmount), 0) from Order o where o.status = 'COMPLETED'")
    BigDecimal sumCompletedRevenue();

    @EntityGraph(attributePaths = "user")
    List<Order> findTop5ByOrderByOrderIdDesc();

    @Query("select oi.productName, sum(oi.quantity) from OrderItem oi "
            + "where oi.order.status <> 'CANCELLED' "
            + "group by oi.productName order by sum(oi.quantity) desc")
    List<Object[]> findTopSelling(Pageable pageable);
}