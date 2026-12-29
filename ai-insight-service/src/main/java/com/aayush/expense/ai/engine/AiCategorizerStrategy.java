package com.aayush.expense.ai.engine;

import com.aayush.expense.ai.dto.AiDtos.CategorizeResponse;

/**
 * Strategy interface for AI Expense Categorization.
 * Currently implemented by LocalRuleBasedCategorizer (zero external APIs).
 * An LLM-backed implementation (e.g., Gemini or Ollama) can be plugged in here
 * without changing any controller or service contract.
 */
public interface AiCategorizerStrategy {
    CategorizeResponse categorize(String title, String merchant, String notes);
}
