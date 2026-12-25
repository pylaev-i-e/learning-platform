package ru.learningplatform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "assignments")
public class Assignment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 10000)
    private String description;

    private Instant dueDate;

    @Column(nullable = false)
    private int maxScore;

    protected Assignment() {
    }

    public Assignment(Lesson lesson, String title, String description, Instant dueDate, int maxScore) {
        this.lesson = lesson;
        update(title, description, dueDate, maxScore);
    }

    public void update(String title, String description, Instant dueDate, int maxScore) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.maxScore = maxScore;
    }

    public boolean isOverdue(Instant submittedAt) {
        return dueDate != null && submittedAt.isAfter(dueDate);
    }

    public boolean acceptsScore(int score) {
        return score >= 0 && score <= maxScore;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Instant getDueDate() {
        return dueDate;
    }

    public int getMaxScore() {
        return maxScore;
    }
}
