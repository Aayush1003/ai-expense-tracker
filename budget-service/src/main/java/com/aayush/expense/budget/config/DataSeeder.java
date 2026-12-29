package com.aayush.expense.budget.config;

import com.aayush.expense.budget.entity.Budget;
import com.aayush.expense.budget.entity.SavingsGoal;
import com.aayush.expense.budget.repository.BudgetRepository;
import com.aayush.expense.budget.repository.SavingsGoalRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedBudgets(BudgetRepository budgetRepo, SavingsGoalRepository goalRepo) {
        return args -> {
            String ym = YearMonth.now().toString();
            if (budgetRepo.count() == 0) {
                budgetRepo.saveAll(List.of(
                        makeBudget(1L, "RENT_MORTGAGE", ym, "25000"),
                        makeBudget(1L, "GROCERIES", ym, "8000"),
                        makeBudget(1L, "UTILITIES", ym, "3500"),
                        makeBudget(1L, "INTERNET_SUBSCRIPTIONS", ym, "2000"),
                        makeBudget(1L, "MAINTENANCE", ym, "3000"),
                        makeBudget(1L, "DINING", ym, "3000")
                ));
            }
            if (goalRepo.count() == 0) {
                goalRepo.saveAll(List.of(
                        makeGoal(1L, "Household Emergency Fund", "150000", "68000", LocalDate.now().plusMonths(8)),
                        makeGoal(1L, "Kitchen Appliance Upgrade", "45000", "18500", LocalDate.now().plusMonths(4))
                ));
            }
        };
    }

    private Budget makeBudget(Long hhId, String cat, String ym, String limit) {
        Budget b = new Budget();
        b.setHouseholdId(hhId);
        b.setCategory(cat);
        b.setMonthYear(ym);
        b.setMonthlyLimit(new BigDecimal(limit));
        return b;
    }

    private SavingsGoal makeGoal(Long hhId, String title, String target, String saved, LocalDate date) {
        SavingsGoal g = new SavingsGoal();
        g.setHouseholdId(hhId);
        g.setTitle(title);
        g.setTargetAmount(new BigDecimal(target));
        g.setSavedAmount(new BigDecimal(saved));
        g.setTargetDate(date);
        return g;
    }
}
