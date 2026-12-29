package com.aayush.expense.budget.controller;

import com.aayush.expense.budget.entity.Budget;
import com.aayush.expense.budget.entity.SavingsGoal;
import com.aayush.expense.budget.repository.BudgetRepository;
import com.aayush.expense.budget.repository.SavingsGoalRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BudgetAndGoalController {

    private final BudgetRepository budgetRepo;
    private final SavingsGoalRepository goalRepo;

    public BudgetAndGoalController(BudgetRepository budgetRepo, SavingsGoalRepository goalRepo) {
        this.budgetRepo = budgetRepo;
        this.goalRepo = goalRepo;
    }

    public record UpsertBudgetRequest(
            @NotNull Long householdId,
            @NotBlank String category,
            String monthYear,
            @NotNull @DecimalMin("1.00") BigDecimal monthlyLimit
    ) {}

    public record CreateGoalRequest(
            @NotNull Long householdId,
            @NotBlank String title,
            @NotNull @DecimalMin("1.00") BigDecimal targetAmount,
            BigDecimal savedAmount,
            LocalDate targetDate
    ) {}

    public record AddContributionRequest(@NotNull @DecimalMin("1.00") BigDecimal amount) {}

    @GetMapping("/budgets")
    public List<Budget> listBudgets(
            @RequestParam Long householdId,
            @RequestParam(required = false) String month) {
        String ym = (month != null && !month.isBlank()) ? month : YearMonth.now().toString();
        return budgetRepo.findByHouseholdIdAndMonthYear(householdId, ym);
    }

    @PostMapping("/budgets")
    public Budget upsertBudget(@Valid @RequestBody UpsertBudgetRequest req) {
        String ym = (req.monthYear() != null && !req.monthYear().isBlank())
                ? req.monthYear()
                : YearMonth.now().toString();

        Budget budget = budgetRepo.findByHouseholdIdAndCategoryAndMonthYear(
                req.householdId(), req.category().toUpperCase(), ym
        ).orElseGet(Budget::new);

        budget.setHouseholdId(req.householdId());
        budget.setCategory(req.category().toUpperCase());
        budget.setMonthYear(ym);
        budget.setMonthlyLimit(req.monthlyLimit());
        return budgetRepo.save(budget);
    }

    @GetMapping("/goals")
    public List<SavingsGoal> listGoals(@RequestParam Long householdId) {
        return goalRepo.findByHouseholdIdOrderByIdAsc(householdId);
    }

    @PostMapping("/goals")
    @ResponseStatus(HttpStatus.CREATED)
    public SavingsGoal createGoal(@Valid @RequestBody CreateGoalRequest req) {
        SavingsGoal goal = new SavingsGoal();
        goal.setHouseholdId(req.householdId());
        goal.setTitle(req.title().trim());
        goal.setTargetAmount(req.targetAmount());
        goal.setSavedAmount(req.savedAmount() != null ? req.savedAmount() : BigDecimal.ZERO);
        goal.setTargetDate(req.targetDate());
        return goalRepo.save(goal);
    }

    @PatchMapping("/goals/{id}/contribute")
    public SavingsGoal contribute(@PathVariable Long id, @Valid @RequestBody AddContributionRequest req) {
        SavingsGoal goal = goalRepo.findById(id).orElseThrow();
        goal.setSavedAmount(goal.getSavedAmount().add(req.amount()));
        return goalRepo.save(goal);
    }
}
