package com.aayush.expense.user.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "households")
public class Household {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, length = 12)
    private String inviteCode;

    @Column(nullable = false)
    private String currency = "INR";

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Household() {}

    public Household(String name, String currency) {
        this.name = name;
        this.currency = (currency != null && !currency.isBlank()) ? currency : "INR";
        this.inviteCode = "HH-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Instant getCreatedAt() { return createdAt; }
}
