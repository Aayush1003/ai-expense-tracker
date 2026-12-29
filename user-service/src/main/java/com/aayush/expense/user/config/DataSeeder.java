package com.aayush.expense.user.config;

import com.aayush.expense.user.entity.Household;
import com.aayush.expense.user.entity.User;
import com.aayush.expense.user.repository.HouseholdRepository;
import com.aayush.expense.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds a sample household ("Home Sweet Home") with two members on first boot
 * so beginners can explore the app immediately without manual SQL setup.
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsers(HouseholdRepository householdRepo, UserRepository userRepo, PasswordEncoder encoder) {
        return args -> {
            if (householdRepo.count() > 0) return;

            Household home = new Household("Home Sweet Home", "INR");
            home.setInviteCode("HH-HOME01");
            home = householdRepo.save(home);

            User aayush = new User();
            aayush.setFullName("Aayush Sharma");
            aayush.setEmail("aayush@home.local");
            aayush.setPasswordHash(encoder.encode("password123"));
            aayush.setRole(User.Role.OWNER);
            aayush.setHousehold(home);
            userRepo.save(aayush);

            User priya = new User();
            priya.setFullName("Priya Sharma");
            priya.setEmail("priya@home.local");
            priya.setPasswordHash(encoder.encode("password123"));
            priya.setRole(User.Role.MEMBER);
            priya.setHousehold(home);
            userRepo.save(priya);
        };
    }
}
