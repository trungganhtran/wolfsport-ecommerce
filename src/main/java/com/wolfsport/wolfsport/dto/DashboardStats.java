package com.wolfsport.wolfsport.dto;

import java.math.BigDecimal;
import java.util.List;

import com.wolfsport.wolfsport.entity.Order;
import com.wolfsport.wolfsport.entity.Product;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardStats {

    private long totalProducts;
    private long activeProducts;
    private long totalCategories;
    private long totalCustomers;
    private long totalOrders;
    private BigDecimal revenue = BigDecimal.ZERO;

    private long pendingOrders;
    private long confirmedOrders;
    private long shippingOrders;
    private long completedOrders;
    private long cancelledOrders;

    private List<Order> latestOrders;
    private List<Product> lowStockProducts;
    /** [0] = tên sản phẩm, [1] = tổng số lượng đã bán. */
    private List<Object[]> topProducts;

    private boolean poolAvailable;
    private String poolName;
    private int poolActive;
    private int poolIdle;
    private int poolTotal;
    private int poolWaiting;
    private int poolMax;
}