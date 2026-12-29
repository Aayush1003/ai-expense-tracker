package com.aayush.expense.ai.engine;

import com.aayush.expense.ai.dto.AiDtos.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class HouseholdInsightEngine {

    public InsightsResponse analyze(InsightsRequest req) {
        BigDecimal total = req.totalSpent() != null ? req.totalSpent() : BigDecimal.ZERO;
        int day = Math.max(1, req.dayOfMonth());
        int daysInMonth = Math.max(day, req.daysInMonth() > 0 ? req.daysInMonth() : 30);

        BigDecimal dailyAvg = total.divide(BigDecimal.valueOf(day), 2, RoundingMode.HALF_UP);
        BigDecimal projected = dailyAvg.multiply(BigDecimal.valueOf(daysInMonth)).setScale(2, RoundingMode.HALF_UP);

        List<InsightItem> items = new ArrayList<>();
        int alertCount = 0;

        Map<String, BigDecimal> spendMap = req.spendByCategory() != null ? req.spendByCategory() : Map.of();
        Map<String, BigDecimal> budgetMap = req.budgetByCategory() != null ? req.budgetByCategory() : Map.of();

        for (var entry : budgetMap.entrySet()) {
            String cat = entry.getKey();
            BigDecimal limit = entry.getValue();
            if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal spent = spendMap.getOrDefault(cat, BigDecimal.ZERO);
            BigDecimal pct = spent.multiply(BigDecimal.valueOf(100)).divide(limit, 1, RoundingMode.HALF_UP);

            if (pct.compareTo(BigDecimal.valueOf(100)) > 0) {
                alertCount++;
                items.add(new InsightItem(
                        "ALERT",
                        cat + " Budget Exceeded",
                        String.format("Spent %s vs %s budget (%s%%). Consider pausing non-essential %s purchases.",
                                spent, limit, pct, cat.toLowerCase()),
                        cat
                ));
            } else if (pct.compareTo(BigDecimal.valueOf(80)) >= 0) {
                items.add(new InsightItem(
                        "WARNING",
                        cat + " Approaching Cap",
                        String.format("You have used %s%% of your %s monthly budget (%s / %s).",
                                pct, cat, spent, limit),
                        cat
                ));
            }
        }

        BigDecimal dining = spendMap.getOrDefault("DINING", BigDecimal.ZERO);
        BigDecimal groceries = spendMap.getOrDefault("GROCERIES", BigDecimal.ZERO);
        if (dining.compareTo(BigDecimal.ZERO) > 0 && groceries.compareTo(BigDecimal.ZERO) > 0
                && dining.compareTo(groceries.multiply(BigDecimal.valueOf(0.5))) > 0) {
            items.add(new InsightItem(
                    "TIP",
                    "Dining vs. Home Cooking",
                    "Dining out is over 50% of your grocery spend. Shifting 2 meals/week to home cooking can save ~15-20% monthly.",
                    "DINING"
            ));
        }

        if (items.isEmpty()) {
            items.add(new InsightItem(
                    "INFO",
                    "Healthy Household Cashflow",
                    String.format("Daily average spend is %s. All tracked household categories are comfortably within budget.", dailyAvg),
                    "OVERALL"
            ));
        }

        String health = alertCount > 0 ? "NEEDS_ATTENTION" : (items.stream().anyMatch(i -> "WARNING".equals(i.severity())) ? "MODERATE" : "EXCELLENT");

        return new InsightsResponse(projected, dailyAvg, health, items);
    }
}
