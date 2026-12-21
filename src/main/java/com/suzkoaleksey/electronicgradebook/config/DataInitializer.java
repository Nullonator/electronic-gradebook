package com.suzkoaleksey.electronicgradebook.config;

import com.suzkoaleksey.electronicgradebook.model.User;
import com.suzkoaleksey.electronicgradebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("teacher").isEmpty()) {
            userRepository.save(new User("teacher", "password", "TEACHER"));
        }
        if (userRepository.findByUsername("dean").isEmpty()) {
            userRepository.save(new User("dean", "password", "DEAN"));
        }
    }
}