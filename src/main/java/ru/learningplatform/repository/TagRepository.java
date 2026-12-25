package ru.learningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {
    boolean existsByName(String name);
}
