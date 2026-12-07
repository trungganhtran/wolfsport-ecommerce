package com.wolfsport.wolfsport.service;

import javax.sql.DataSource;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wolfsport.wolfsport.dto.DashboardStats;
import com.wolfsport.wolfsport.entity.Order;
import com.wolfsport.wolfsport.entity.Product;
import com.wolfsport.wolfsport.entity.User;
import com.wolfsport.wolfsport.repository.CategoryRepository;
import com.wolfsport.wolfsport.repository.OrderRepository;
import com.wolfsport.wolfsport.repository.ProductRepository;
import com.wolfsport.wolfsport.repository.UserRepository;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;

@Service
public class DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final DataSource dataSource;

    public DashboardService(ProductRepository productRepository, CategoryRepository categoryRepository,
            UserRepository userRepository, OrderRepository orderRepository, DataSource dataSource) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.dataSource = dataSource;
    }

    @Transactional(readOnly = true)
    public DashboardStats collect() {
        DashboardStats s = new DashboardStats();

        s.setTotalProducts(productRepository.count());
        s.setActiveProducts(productRepository.countByStatus(Product.STATUS_ACTIVE));
        s.setTotalCategories(categoryRepository.count());
        s.setTotalCustomers(userRepository.countByRole(User.ROLE_CUSTOMER));
        s.setTotalOrders(orderRepository.count());
        s.setRevenue(orderRepository.sumCompletedRevenue());

        s.setPendingOrders(orderRepository.countByStatus(Order.STATUS_PENDING));
        s.setConfirmedOrders(orderRepository.countByStatus(Order.STATUS_CONFIRMED));
        s.setShippingOrders(orderRepository.countByStatus(Order.STATUS_SHIPPING));
        s.setCompletedOrders(orderRepository.countByStatus(Order.STATUS_COMPLETED));
        s.setCancelledOrders(orderRepository.countByStatus(Order.STATUS_CANCELLED));

        s.setLatestOrders(orderRepository.findTop5ByOrderByOrderIdDesc());
        s.setLowStockProducts(productRepository
                .findTop5ByStatusAndStockQuantityLessThanEqualOrderByStockQuantityAsc(
                        Product.STATUS_ACTIVE, LOW_STOCK_THRESHOLD));
        s.setTopProducts(orderRepository.findTopSelling(PageRequest.of(0, 5)));

        fillPoolInfo(s);
        return s;
    }

    private void fillPoolInfo(DashboardStats s) {
        try {
            HikariDataSource hikari = dataSource.unwrap(HikariDataSource.class);
            HikariPoolMXBean pool = hikari.getHikariPoolMXBean();
            if (pool != null) {
                s.setPoolAvailable(true);
                s.setPoolName(hikari.getPoolName());
                s.setPoolActive(pool.getActiveConnections());
                s.setPoolIdle(pool.getIdleConnections());
                s.setPoolTotal(pool.getTotalConnections());
                s.setPoolWaiting(pool.getThreadsAwaitingConnection());
                s.setPoolMax(hikari.getMaximumPoolSize());
            }
        } catch (Exception e) {
            s.setPoolAvailable(false);
        }
    }
}