package org.example.session20_1.config;

import lombok.RequiredArgsConstructor;
import org.example.session20_1.model.entity.Employee;
import org.example.session20_1.model.entity.Role;
import org.example.session20_1.repository.EmployeeRepository;
import org.example.session20_1.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Role userRole = roleRepository.findByRoleName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().roleName("ROLE_USER").build()));
        Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build()));

        if (employeeRepository.findByUsername("admin").isEmpty()) {
            Employee employee = Employee.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .active(true)
                    .roles(Set.of(userRole, adminRole))
                    .build();
            employeeRepository.save(employee);
        }
    }
}

