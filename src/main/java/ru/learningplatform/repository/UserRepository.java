package ru.learningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
