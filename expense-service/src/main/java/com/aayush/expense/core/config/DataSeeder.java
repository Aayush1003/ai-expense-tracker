package com.aayush.expense.core.config;

import com.aayush.expense.core.entity.Expense;
import com.aayush.expense.core.entity.ExpenseCategory;
import com.aayush.expense.core.entity.RecurringBill;
import com.aayush.expense.core.repository.ExpenseRepository;
import com.aayush.expense.core.repository.RecurringBillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedExpenses(ExpenseRepository expenseRepo, RecurringBillRepository billRepo) {
        return args -> {
            if (expenseRepo.count() > 0) return;

            LocalDate now = LocalDate.now();
            List<Expense> sample = List.of(
                    makeExpense(1L, 1L, "Aayush Sharma", "Monthly Apartment Rent", "Prestige Residency", "24000", ExpenseCategory.RENT_MORTGAGE, "BANK_TRANSFER", now.withDayOfMonth(1), true),
                    makeExpense(1L, 2L, "Priya Sharma", "Weekly Groceries & Milk", "DMart", "3450", ExpenseCategory.GROCERIES, "UPI", now.minusDays(3), false),
                    makeExpense(1L, 1L, "Aayush Sharma", "Electricity Bill", "BESCOM", "2180", ExpenseCategory.UTILITIES, "UPI", now.minusDays(5), true),
                    makeExpense(1L, 2L, "Priya Sharma", "Fiber Broadband 300Mbps", "Airtel", "1179", ExpenseCategory.INTERNET_SUBSCRIPTIONS, "CARD", now.minusDays(7), true),
                    makeExpense(1L, 1L, "Aayush Sharma", "Plumber & Kitchen Sink Fix", "Urban Company", "850", ExpenseCategory.MAINTENANCE, "UPI", now.minusDays(2), false),
                    makeExpense(1L, 2L, "Priya Sharma", "Family Weekend Dinner", "Biryani Blues", "1620", ExpenseCategory.DINING, "CARD", now.minusDays(1), false),
                    makeExpense(1L, 1L, "Aayush Sharma", "Fresh Vegetables & Fruits", "BigBasket", "1290", ExpenseCategory.GROCERIES, "UPI", now, false)
            );
            expenseRepo.saveAll(sample);

            if (billRepo.count() == 0) {
                billRepo.saveAll(List.of(
                        makeBill(1L, "Apartment Rent", ExpenseCategory.RENT_MORTGAGE, "24000", 1, "BANK_TRANSFER", true),
                        makeBill(1L, "BESCOM Electricity", ExpenseCategory.UTILITIES, "2200", 10, "UPI", false),
                        makeBill(1L, "Airtel Fiber Wi-Fi", ExpenseCategory.INTERNET_SUBSCRIPTIONS, "1179", 15, "AUTO_DEBIT", true),
                        makeBill(1L, "Maid & Housekeeping", ExpenseCategory.MAINTENANCE, "4500", 5, "UPI", false)
                ));
            }
        };
    }

    private Expense makeExpense(Long hhId, Long userId, String userName, String title, String merchant,
                                String amount, ExpenseCategory cat, String method, LocalDate date, boolean recurring) {
        Expense e = new Expense();
        e.setHouseholdId(hhId);
        e.setPaidByUserId(userId);
        e.setPaidByName(userName);
        e.setTitle(title);
        e.setMerchant(merchant);
        e.setAmount(new BigDecimal(amount));
        e.setCategory(cat);
        e.setPaymentMethod(method);
        e.setExpenseDate(date);
        e.setRecurring(recurring);
        return e;
    }

    private RecurringBill makeBill(Long hhId, String title, ExpenseCategory cat, String amount, int dueDay, String method, boolean autoPay) {
        RecurringBill b = new RecurringBill();
        b.setHouseholdId(hhId);
        b.setTitle(title);
        b.setCategory(cat);
        b.setAmount(new BigDecimal(amount));
        b.setDueDayOfMonth(dueDay);
        b.setPaymentMethod(method);
        b.setAutoPay(autoPay);
        return b;
    }
}
