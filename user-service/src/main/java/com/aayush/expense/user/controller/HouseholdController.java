package com.aayush.expense.user.controller;

import com.aayush.expense.user.dto.AuthDtos.UserSummary;
import com.aayush.expense.user.entity.Household;
import com.aayush.expense.user.service.UserHouseholdService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/households")
public class HouseholdController {

    private final UserHouseholdService service;

    public HouseholdController(UserHouseholdService service) {
        this.service = service;
    }

    @GetMapping("/{householdId}")
    public Household getHousehold(@PathVariable Long householdId) {
        return service.getHousehold(householdId);
    }

    @GetMapping("/{householdId}/members")
    public List<UserSummary> getMembers(@PathVariable Long householdId) {
        return service.getHouseholdMembers(householdId);
    }
}
