package com.aayush.expense.ai.engine;

import com.aayush.expense.ai.dto.AiDtos.CategorizeResponse;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LocalRuleBasedCategorizer implements AiCategorizerStrategy {

    private static final Map<String, List<String>> CATEGORY_KEYWORDS = Map.ofEntries(
            Map.entry("GROCERIES", List.of("grocery", "groceries", "milk", "vegetable", "vegetables", "fruit", "fruits", "dmart", "bigbasket", "blinkit", "zepto", "instamart", "supermarket", "rice", "bread", "eggs", "kirana", "ration")),
            Map.entry("UTILITIES", List.of("electricity", "power", "water", "gas", "cylinder", "lpg", "bescom", "tata power", "bill", "eb", "sewage", "solar")),
            Map.entry("RENT_MORTGAGE", List.of("rent", "mortgage", "emi", "landlord", "lease", "housing", "society", "maintenance charge", "apartment")),
            Map.entry("MAINTENANCE", List.of("plumber", "electrician", "repair", "carpenter", "maid", "housekeeping", "cleaning", "urban company", "paint", "ac service", "appliance", "fix")),
            Map.entry("INTERNET_SUBSCRIPTIONS", List.of("wifi", "wi-fi", "broadband", "fiber", "internet", "airtel", "jio", "act", "netflix", "prime", "spotify", "hotstar", "subscription", "recharge", "mobile")),
            Map.entry("DINING", List.of("dinner", "lunch", "breakfast", "restaurant", "cafe", "coffee", "swiggy", "zomato", "pizza", "biryani", "burger", "food", "bakery", "snacks")),
            Map.entry("HEALTHCARE", List.of("doctor", "hospital", "pharmacy", "medicine", "medical", "apollo", "1mg", "pharmeasy", "clinic", "dental", "checkup", "lab", "health")),
            Map.entry("TRANSPORT", List.of("uber", "ola", "rapido", "metro", "bus", "train", "petrol", "diesel", "fuel", "parking", "toll", "auto", "cab", "flight")),
            Map.entry("EDUCATION", List.of("school", "tuition", "books", "course", "udemy", "college", "fees", "stationery", "exam")),
            Map.entry("SHOPPING", List.of("amazon", "flipkart", "myntra", "clothes", "shoes", "furniture", "decor", "ikea", "electronics", "gift"))
    );

    @Override
    public CategorizeResponse categorize(String title, String merchant, String notes) {
        String combined = String.join(" ",
                title != null ? title : "",
                merchant != null ? merchant : "",
                notes != null ? notes : ""
        ).toLowerCase(Locale.ROOT);

        String bestCategory = "OTHER";
        int bestScore = 0;
        List<String> matchedTokens = new ArrayList<>();

        for (var entry : CATEGORY_KEYWORDS.entrySet()) {
            int score = 0;
            List<String> hits = new ArrayList<>();
            for (String kw : entry.getValue()) {
                if (combined.contains(kw)) {
                    score += kw.contains(" ") ? 3 : 2;
                    hits.add(kw);
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestCategory = entry.getKey();
                matchedTokens = hits;
            }
        }

        if (bestScore == 0) {
            return new CategorizeResponse("OTHER", 0.45, "No strong household keyword match; defaulted to OTHER");
        }

        double confidence = Math.min(0.98, 0.68 + (bestScore * 0.06));
        return new CategorizeResponse(
                bestCategory,
                Math.round(confidence * 100.0) / 100.0,
                "Matched household signals: " + String.join(", ", matchedTokens)
        );
    }
}
