package com.aayush.expense.core.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ai-insight-service")
public interface AiInsightClient {

    record CategorizeRequest(String title, String merchant, String notes) {}
    record CategorizeResponse(String category, double confidence, String reasoning) {}

    @PostMapping("/api/ai/categorize")
    CategorizeResponse categorize(@RequestBody CategorizeRequest request);
}
