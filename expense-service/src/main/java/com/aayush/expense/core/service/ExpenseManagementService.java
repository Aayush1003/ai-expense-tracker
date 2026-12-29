package com.aayush.expense.core.service;

import com.aayush.expense.core.client.AiInsightClient;
import com.aayush.expense.core.dto.ExpenseDtos.*;
import com.aayush.expense.core.entity.Expense;
import com.aayush.expense.core.entity.ExpenseCategory;
import com.aayush.expense.core.entity.RecurringBill;
import com.aayush.expense.core.repository.ExpenseRepository;
import com.aayush.expense.core.repository.RecurringBillRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class ExpenseManagementService {

    private static final Logger log = LoggerFactory.getLogger(ExpenseManagementService.class);

    private final ExpenseRepository expenseRepository;
    private final RecurringBillRepository billRepository;
    private final AiInsightClient aiClient;

    public ExpenseManagementService(
            ExpenseRepository expenseRepository,
            RecurringBillRepository billRepository,
            AiInsightClient aiClient) {
        this.expenseRepository = expenseRepository;
        this.billRepository = billRepository;
        this.aiClient = aiClient;
    }

    public List<Expense> listExpenses(Long householdId, YearMonth month) {
        if (month != null) {
            return expenseRepository.findByHouseholdIdAndExpenseDateBetweenOrderByExpenseDateDesc(
                    householdId, month.atDay(1), month.atEndOfMonth());
        }
        return expenseRepository.findByHouseholdIdOrderByExpenseDateDescIdDesc(householdId);
    }

    @CircuitBreaker(name = "aiCategorizer", fallbackMethod = "categorizeFallback")
    public AiInsightClient.CategorizeResponse safeCategorize(String title, String merchant, String notes) {
        return aiClient.categorize(new AiInsightClient.CategorizeRequest(title, merchant, notes));
    }

    @SuppressWarnings("unused")
    public AiInsightClient.CategorizeResponse categorizeFallback(String title, String merchant, String notes, Throwable t) {
        log.warn("AI Categorizer unavailable ({}), falling back to OTHER", t.getMessage());
        return new AiInsightClient.CategorizeResponse("OTHER", 0.0, "Fallback: AI service unreachable");
    }

    public Expense createExpense(CreateExpenseRequest req) {
        Expense expense = new Expense();
        expense.setHouseholdId(req.householdId());
        expense.setPaidByUserId(req.paidByUserId());
        expense.setPaidByName(req.paidByName());
        expense.setTitle(req.title().trim());
        expense.setMerchant(req.merchant());
        expense.setAmount(req.amount());
        expense.setPaymentMethod(req.paymentMethod() != null ? req.paymentMethod() : "UPI");
        expense.setExpenseDate(req.expenseDate() != null ? req.expenseDate() : LocalDate.now());
        expense.setRecurring(req.recurring());
        expense.setNotes(req.notes());

        if (req.category() == null) {
            var aiRes = safeCategorize(req.title(), req.merchant(), req.notes());
            try {
                expense.setCategory(ExpenseCategory.valueOf(aiRes.category()));
            } catch (IllegalArgumentException ex) {
                expense.setCategory(ExpenseCategory.OTHER);
            }
            expense.setAiCategorized(true);
            expense.setAiConfidence(aiRes.confidence());
        } else {
            expense.setCategory(req.category());
            expense.setAiCategorized(false);
        }

        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found");
        }
        expenseRepository.deleteById(id);
    }

    public HouseholdExpenseSummary getMonthlySummary(Long householdId, YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now();
        List<Expense> expenses = expenseRepository.findByHouseholdIdAndExpenseDateBetweenOrderByExpenseDateDesc(
                householdId, target.atDay(1), target.atEndOfMonth());

        BigDecimal total = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> byCategory = new LinkedHashMap<>();
        Map<Long, BigDecimal> paidByMember = new LinkedHashMap<>();
        Map<Long, String> memberNames = new LinkedHashMap<>();

        for (Expense e : expenses) {
            byCategory.merge(e.getCategory().name(), e.getAmount(), BigDecimal::add);
            paidByMember.merge(e.getPaidByUserId(), e.getAmount(), BigDecimal::add);
            memberNames.putIfAbsent(e.getPaidByUserId(), e.getPaidByName());
        }

        List<MemberSplit> splits = new ArrayList<>();
        if (!paidByMember.isEmpty()) {
            BigDecimal fairShare = total.divide(BigDecimal.valueOf(paidByMember.size()), 2, RoundingMode.HALF_UP);
            for (var entry : paidByMember.entrySet()) {
                BigDecimal paid = entry.getValue();
                splits.add(new MemberSplit(
                        entry.getKey(),
                        memberNames.get(entry.getKey()),
                        paid,
                        fairShare,
                        paid.subtract(fairShare)
                ));
            }
        }

        return new HouseholdExpenseSummary(
                householdId,
                target.toString(),
                total,
                expenses.size(),
                byCategory,
                splits
        );
    }

    public List<RecurringBill> listBills(Long householdId) {
        return billRepository.findByHouseholdIdAndActiveTrueOrderByDueDayOfMonthAsc(householdId);
    }

    public RecurringBill createBill(CreateRecurringBillRequest req) {
        RecurringBill bill = new RecurringBill();
        bill.setHouseholdId(req.householdId());
        bill.setTitle(req.title().trim());
        bill.setCategory(req.category());
        bill.setAmount(req.amount());
        bill.setDueDayOfMonth(req.dueDayOfMonth());
        bill.setPaymentMethod(req.paymentMethod() != null ? req.paymentMethod() : "AUTO_DEBIT");
        bill.setAutoPay(req.autoPay());
        return billRepository.save(bill);
    }

    public void deleteBill(Long id) {
        billRepository.deleteById(id);
    }
}
