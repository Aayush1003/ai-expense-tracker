package com.aayush.expense.ai.controller;

import com.aayush.expense.ai.dto.AiDtos.*;
import com.aayush.expense.ai.engine.AiCategorizerStrategy;
import com.aayush.expense.ai.engine.HouseholdInsightEngine;
import com.aayush.expense.ai.engine.NaturalLanguageExpenseParser;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiInsightController {

    private final AiCategorizerStrategy categorizer;
    private final NaturalLanguageExpenseParser parser;
    private final HouseholdInsightEngine insightEngine;

    public AiInsightController(
            AiCategorizerStrategy categorizer,
            NaturalLanguageExpenseParser parser,
            HouseholdInsightEngine insightEngine) {
        this.categorizer = categorizer;
        this.parser = parser;
        this.insightEngine = insightEngine;
    }

    @PostMapping("/categorize")
    public CategorizeResponse categorize(@RequestBody CategorizeRequest request) {
        return categorizer.categorize(request.title(), request.merchant(), request.notes());
    }

    @PostMapping("/parse")
    public ParsedExpenseResponse parse(@RequestBody ParseExpenseRequest request) {
        return parser.parse(request.text());
    }

    @PostMapping("/insights")
    public InsightsResponse insights(@RequestBody InsightsRequest request) {
        return insightEngine.analyze(request);
    }
}
