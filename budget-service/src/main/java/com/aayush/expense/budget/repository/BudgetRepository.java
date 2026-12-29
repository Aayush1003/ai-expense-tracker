package com.aayush.expense.budget.repository;

import com.aayush.expense.budget.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByHouseholdIdAndMonthYear(Long householdId, String monthYear);
    Optional<Budget> findByHouseholdIdAndCategoryAndMonthYear(Long householdId, String category, String monthYear);
}
