package com.aayush.expense.budget.repository;

import com.aayush.expense.budget.entity.SavingsGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {
    List<SavingsGoal> findByHouseholdIdOrderByIdAsc(Long householdId);
}
