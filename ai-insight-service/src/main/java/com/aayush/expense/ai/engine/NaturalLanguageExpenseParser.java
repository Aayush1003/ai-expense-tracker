package com.aayush.expense.ai.engine;

import com.aayush.expense.ai.dto.AiDtos.CategorizeResponse;
import com.aayush.expense.ai.dto.AiDtos.ParsedExpenseResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses natural-language household expense entries such as:
 * "Paid 1450 for groceries and milk at DMart via UPI"
 * into structured expense fields.
 */
@Service
public class NaturalLanguageExpenseParser {

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?:rs\\.?|inr|₹|\\$)?\\s*(\\d+(?:,\\d{3})*(?:\\.\\d{1,2})?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern MERCHANT_PATTERN = Pattern.compile("\\b(?:at|from|to)\\s+([A-Za-z0-9 &'-]{2,28}?)(?:\\s+(?:via|by|using|for|on)\\b|$)", Pattern.CASE_INSENSITIVE);

    private final AiCategorizerStrategy categorizer;

    public NaturalLanguageExpenseParser(AiCategorizerStrategy categorizer) {
        this.categorizer = categorizer;
    }

    public ParsedExpenseResponse parse(String rawText) {
        String text = rawText != null ? rawText.trim() : "";
        String lower = text.toLowerCase(Locale.ROOT);

        BigDecimal amount = BigDecimal.ZERO;
        Matcher amountMatcher = AMOUNT_PATTERN.matcher(text);
        if (amountMatcher.find()) {
            String numeric = amountMatcher.group(1).replace(",", "");
            amount = new BigDecimal(numeric);
        }

        String merchant = null;
        Matcher merchantMatcher = MERCHANT_PATTERN.matcher(text);
        if (merchantMatcher.find()) {
            merchant = merchantMatcher.group(1).trim();
        }

        String paymentMethod = "UPI";
        if (lower.contains("credit card") || lower.contains("debit card") || lower.contains("card")) {
            paymentMethod = "CARD";
        } else if (lower.contains("cash")) {
            paymentMethod = "CASH";
        } else if (lower.contains("bank") || lower.contains("neft") || lower.contains("imps") || lower.contains("transfer")) {
            paymentMethod = "BANK_TRANSFER";
        } else if (lower.contains("auto")) {
            paymentMethod = "AUTO_DEBIT";
        }

        boolean recurring = lower.contains("monthly") || lower.contains("rent")
                || lower.contains("bill") || lower.contains("subscription") || lower.contains("emi");

        CategorizeResponse cat = categorizer.categorize(text, merchant, null);

        String cleanTitle = text.length() > 60 ? text.substring(0, 57) + "..." : text;
        if (cleanTitle.isBlank()) {
            cleanTitle = "Household Expense";
        }

        return new ParsedExpenseResponse(
                cleanTitle,
                merchant,
                amount,
                cat.category(),
                paymentMethod,
                recurring,
                cat.confidence(),
                cat.reasoning()
        );
    }
}
