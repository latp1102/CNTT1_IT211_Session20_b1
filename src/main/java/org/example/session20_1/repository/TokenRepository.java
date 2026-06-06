package org.example.session20_1.repository;

import org.example.session20_1.model.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByTokenValue(String token);
    List<Token> findAllByEmployeeId(Long employeeId);
}
