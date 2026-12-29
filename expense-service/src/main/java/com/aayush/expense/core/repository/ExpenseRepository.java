package com.aayush.expense.core.repository;

import com.aayush.expense.core.entity.Expense;
import com.aayush.expense.core.entity.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByHouseholdIdOrderByExpenseDateDescIdDesc(Long householdId);
    List<Expense> findByHouseholdIdAndExpenseDateBetweenOrderByExpenseDateDesc(
            Long householdId, LocalDate start, LocalDate end);
    List<Expense> findByHouseholdIdAndCategoryOrderByExpenseDateDesc(
            Long householdId, ExpenseCategory category);
}
