package ru.learningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
}
