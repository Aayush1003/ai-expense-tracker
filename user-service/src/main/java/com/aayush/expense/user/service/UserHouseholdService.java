package com.aayush.expense.user.service;

import com.aayush.expense.user.dto.AuthDtos.*;
import com.aayush.expense.user.entity.Household;
import com.aayush.expense.user.entity.User;
import com.aayush.expense.user.repository.HouseholdRepository;
import com.aayush.expense.user.repository.UserRepository;
import com.aayush.expense.user.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserHouseholdService {

    private final UserRepository userRepository;
    private final HouseholdRepository householdRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserHouseholdService(
            UserRepository userRepository,
            HouseholdRepository householdRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.householdRepository = householdRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email().toLowerCase())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        Household household;
        User.Role role;

        if (req.inviteCode() != null && !req.inviteCode().isBlank()) {
            household = householdRepository.findByInviteCode(req.inviteCode().trim().toUpperCase())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid household invite code"));
            role = User.Role.MEMBER;
        } else {
            String hhName = (req.householdName() != null && !req.householdName().isBlank())
                    ? req.householdName().trim()
                    : req.fullName().split(" ")[0] + "'s Household";
            household = householdRepository.save(new Household(hhName, req.currency()));
            role = User.Role.OWNER;
        }

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(role);
        user.setHousehold(household);

        User saved = userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(saved), toSummary(saved));
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return new AuthResponse(jwtService.generateToken(user), toSummary(user));
    }

    public List<UserSummary> getHouseholdMembers(Long householdId) {
        return userRepository.findByHouseholdId(householdId).stream()
                .map(this::toSummary)
                .toList();
    }

    public Household getHousehold(Long householdId) {
        return householdRepository.findById(householdId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Household not found"));
    }

    private UserSummary toSummary(User u) {
        Household hh = u.getHousehold();
        return new UserSummary(
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getRole().name(),
                hh != null ? hh.getId() : null,
                hh != null ? hh.getName() : null,
                hh != null ? hh.getInviteCode() : null,
                hh != null ? hh.getCurrency() : "INR"
        );
    }
}
