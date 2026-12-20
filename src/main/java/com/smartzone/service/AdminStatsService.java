package com.smartzone.service;

import com.smartzone.dao.AnalyticsDao;
import com.smartzone.dao.OrderDao;
import com.smartzone.dao.ProductDao;
import com.smartzone.dao.StatsDao;
import com.smartzone.dto.DashboardStats;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Numbers of the admin dashboard. Everything is read from the database at the moment the page opens. */
@Service
public class AdminStatsService {
    private final StatsDao statsDao;
    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final AnalyticsDao analyticsDao;
    private final AnalyticsService analyticsService;
    private final UserService userService;

    public AdminStatsService(StatsDao statsDao, ProductDao productDao, OrderDao orderDao, AnalyticsDao analyticsDao,
                             AnalyticsService analyticsService, UserService userService) {
        this.statsDao = statsDao;
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.analyticsDao = analyticsDao;
        this.analyticsService = analyticsService;
        this.userService = userService;
    }

    public DashboardStats dashboard() {
        BigDecimal revenue = statsDao.totalRevenue();
        long paid = statsDao.paidOrderCount();
        BigDecimal average = paid == 0
                ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(paid), 0, RoundingMode.HALF_UP);
        LocalDateTime allTime = LocalDateTime.of(2000, 1, 1, 0, 0);
        return new DashboardStats(revenue, statsDao.orderCount(), userService.countCustomers(),
                average, productDao.count(), productDao.findLowStock(), orderDao.findRecent(6),
                analyticsService.dailyRevenue(14), analyticsDao.ordersByStatus(allTime),
                analyticsService.withBars(analyticsDao.topProducts(allTime, 5)));
    }
}
