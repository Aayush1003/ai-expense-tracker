package com.aayush.expense.ai.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AiDtos {

    public record CategorizeRequest(String title, String merchant, String notes) {}

    public record CategorizeResponse(String category, double confidence, String reasoning) {}

    public record ParseExpenseRequest(String text) {}

    public record ParsedExpenseResponse(
            String title,
            String merchant,
            BigDecimal amount,
            String category,
            String paymentMethod,
            boolean recurring,
            double confidence,
            String reasoning
    ) {}

    public record InsightsRequest(
            Long householdId,
            BigDecimal totalSpent,
            int dayOfMonth,
            int daysInMonth,
            Map<String, BigDecimal> spendByCategory,
            Map<String, BigDecimal> budgetByCategory
    ) {}

    public record InsightItem(
            String severity, // INFO, WARNING, ALERT, TIP
            String title,
            String message,
            String category
    ) {}

    public record InsightsResponse(
            BigDecimal projectedMonthEndSpend,
            BigDecimal dailyAverageSpend,
            String healthScore,
            List<InsightItem> insights
    ) {}
}
