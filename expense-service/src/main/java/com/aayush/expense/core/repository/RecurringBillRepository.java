package com.aayush.expense.core.repository;

import com.aayush.expense.core.entity.RecurringBill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecurringBillRepository extends JpaRepository<RecurringBill, Long> {
    List<RecurringBill> findByHouseholdIdAndActiveTrueOrderByDueDayOfMonthAsc(Long householdId);
}
