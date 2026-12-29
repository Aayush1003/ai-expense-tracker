package com.aayush.expense.core.controller;

import com.aayush.expense.core.dto.ExpenseDtos.CreateRecurringBillRequest;
import com.aayush.expense.core.entity.RecurringBill;
import com.aayush.expense.core.service.ExpenseManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recurring-bills")
public class RecurringBillController {

    private final ExpenseManagementService service;

    public RecurringBillController(ExpenseManagementService service) {
        this.service = service;
    }

    @GetMapping
    public List<RecurringBill> list(@RequestParam Long householdId) {
        return service.listBills(householdId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecurringBill create(@Valid @RequestBody CreateRecurringBillRequest request) {
        return service.createBill(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteBill(id);
    }
}
