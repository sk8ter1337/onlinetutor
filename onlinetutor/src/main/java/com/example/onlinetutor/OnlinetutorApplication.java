package com.example.onlinetutor;

import com.example.onlinetutor.model.User;
import com.example.onlinetutor.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class OnlinetutorApplication {

	public static void main(String[] args) {
		SpringApplication.run(OnlinetutorApplication.class, args);
	}

	@Bean
	CommandLineRunner init(UserRepository repo, PasswordEncoder encoder) {
		return args -> {
			if (repo.findByUsername("teacher").isEmpty()) {
				User user = new User();
				user.setUsername("teacher");
				user.setPassword(encoder.encode("1234"));
				user.setRole("TEACHER");
				repo.save(user);
			}
			if (repo.findByUsername("student").isEmpty()) {
				User user = new User();
				user.setUsername("student");
				user.setPassword(encoder.encode("pass123"));
				user.setRole("STUDENT");
				repo.save(user);
			}
			if (repo.findByUsername("student2").isEmpty()) {
				User user = new User();
				user.setUsername("student2");
				user.setPassword(encoder.encode("pass124"));
				user.setRole("STUDENT");
				repo.save(user);
			}
		};
	}
}
