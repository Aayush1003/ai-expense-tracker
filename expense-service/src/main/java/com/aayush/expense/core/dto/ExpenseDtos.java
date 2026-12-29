package com.aayush.expense.core.dto;

import com.aayush.expense.core.entity.ExpenseCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ExpenseDtos {

    public record CreateExpenseRequest(
            @NotNull Long householdId,
            @NotNull Long paidByUserId,
            @NotBlank String paidByName,
            @NotBlank String title,
            String merchant,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            ExpenseCategory category,
            String paymentMethod,
            LocalDate expenseDate,
            boolean recurring,
            String notes
    ) {}

    public record CreateRecurringBillRequest(
            @NotNull Long householdId,
            @NotBlank String title,
            @NotNull ExpenseCategory category,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotNull Integer dueDayOfMonth,
            String paymentMethod,
            boolean autoPay
    ) {}

    public record MemberSplit(
            Long userId,
            String memberName,
            BigDecimal totalPaid,
            BigDecimal fairShare,
            BigDecimal netBalance
    ) {}

    public record HouseholdExpenseSummary(
            Long householdId,
            String month,
            BigDecimal totalSpent,
            long transactionCount,
            Map<String, BigDecimal> byCategory,
            List<MemberSplit> memberSplits
    ) {}
}
