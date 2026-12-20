package com.smartzone.service;

import com.smartzone.dao.AnalyticsDao;
import com.smartzone.dto.AnalyticsReport;
import com.smartzone.dto.DailyRevenue;
import com.smartzone.dto.SalesRow;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Sales analytics for a period of 7, 30, 90 or 365 days. */
@Service
public class AnalyticsService {
    public static final Set<Integer> PERIODS = Set.of(7, 30, 90, 365);

    private final AnalyticsDao analyticsDao;

    public AnalyticsService(AnalyticsDao analyticsDao) {
        this.analyticsDao = analyticsDao;
    }

    public AnalyticsReport report(int days) {
        int period = PERIODS.contains(days) ? days : 30;
        LocalDateTime from = startOf(period);
        BigDecimal revenue = analyticsDao.revenueSince(from);
        long orders = analyticsDao.ordersSince(from);
        BigDecimal average = orders == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(orders), 0, RoundingMode.HALF_UP);
        List<DailyRevenue> daily = period <= 90 ? dailyRevenue(period) : List.of();
        return new AnalyticsReport(period, revenue, orders, analyticsDao.unitsSoldSince(from), average,
                analyticsDao.cancelledSince(from), daily,
                withBars(analyticsDao.topProducts(from, 10)),
                withBars(analyticsDao.salesByCategory(from)),
                withBars(analyticsDao.revenueByMonth(12)),
                analyticsDao.ordersByStatus(from));
    }

    /** One bar per day of the period, days without orders included (revenue 0). */
    public List<DailyRevenue> dailyRevenue(int days) {
        Map<LocalDate, DailyRevenue> found = new HashMap<>();
        analyticsDao.revenueByDay(startOf(days)).forEach(d -> found.put(d.getDay(), d));
        List<DailyRevenue> result = new ArrayList<>();
        LocalDate first = LocalDate.now().minusDays(days - 1L);
        for (int i = 0; i < days; i++) {
            LocalDate day = first.plusDays(i);
            result.add(found.getOrDefault(day, new DailyRevenue(day, BigDecimal.ZERO, 0)));
        }
        BigDecimal max = result.stream().map(DailyRevenue::getRevenue).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        result.forEach(d -> d.setPercentOfMax(percent(d.getRevenue(), max)));
        return result;
    }

    /** Fills percentOfMax so the template can draw horizontal bars. */
    public List<SalesRow> withBars(List<SalesRow> rows) {
        BigDecimal max = rows.stream().map(SalesRow::getRevenue).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        rows.forEach(r -> r.setPercentOfMax(percent(r.getRevenue(), max)));
        return rows;
    }

    private static int percent(BigDecimal value, BigDecimal max) {
        if (max.signum() == 0) return 0;
        return value.multiply(BigDecimal.valueOf(100)).divide(max, 0, RoundingMode.HALF_UP).intValue();
    }

    private static LocalDateTime startOf(int days) {
        return LocalDate.now().minusDays(days - 1L).atStartOfDay();
    }
}
