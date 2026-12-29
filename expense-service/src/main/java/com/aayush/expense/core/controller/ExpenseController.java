package com.aayush.expense.core.controller;

import com.aayush.expense.core.dto.ExpenseDtos.*;
import com.aayush.expense.core.entity.Expense;
import com.aayush.expense.core.service.ExpenseManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseManagementService service;

    public ExpenseController(ExpenseManagementService service) {
        this.service = service;
    }

    @GetMapping
    public List<Expense> list(
            @RequestParam Long householdId,
            @RequestParam(required = false) String month) {
        YearMonth ym = (month != null && !month.isBlank()) ? YearMonth.parse(month) : null;
        return service.listExpenses(householdId, ym);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Expense create(@Valid @RequestBody CreateExpenseRequest request) {
        return service.createExpense(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteExpense(id);
    }

    @GetMapping("/summary")
    public HouseholdExpenseSummary summary(
            @RequestParam Long householdId,
            @RequestParam(required = false) String month) {
        YearMonth ym = (month != null && !month.isBlank()) ? YearMonth.parse(month) : null;
        return service.getMonthlySummary(householdId, ym);
    }
}
