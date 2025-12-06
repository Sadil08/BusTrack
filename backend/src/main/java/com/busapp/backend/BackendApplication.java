package com.busapp.backend;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.busapp.backend.entity.Role;
import com.busapp.backend.entity.User;
import com.busapp.backend.repository.UserRepository;
import com.busapp.backend.entity.UserType;
import java.util.Set;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

	@Bean
    public CommandLineRunner initAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin") == null) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("12345678"));
                admin.setType(UserType.ADMIN);

                userRepository.save(admin);
                System.out.println("✅ Default admin created: admin@eduapp.com / 12345678");
            }
        };
    }

}
