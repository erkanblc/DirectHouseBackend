package com.housesbackend.housesbackend;

import com.housesbackend.housesbackend.model.User;
import com.housesbackend.housesbackend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class HousesbackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(HousesbackendApplication.class, args);
	}

	// Uygulama başlarken örnek kullanıcılar ekleyelim
	@Bean
	CommandLineRunner init(UserRepository userRepository) {
		return args -> {
			if (userRepository.findByUsername("admin").isEmpty()) {
				User admin = new User();
				admin.setUsername("admin");
				admin.setEmail("admin@example.com");
				admin.setPassword("admin");
				admin.setRole(1);
				userRepository.save(admin);
			}

			if (userRepository.findByUsername("user").isEmpty()) {
				User user = new User();
				user.setUsername("user");
				user.setEmail("user@example.com");
				user.setPassword("user");
				user.setRole(2);
				userRepository.save(user);
			}
		};
	}
}