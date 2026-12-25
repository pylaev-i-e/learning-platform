package ru.learningplatform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Role role;

    @OneToMany(mappedBy = "teacher")
    @OrderBy("id ASC")
    private List<Course> coursesTaught = new ArrayList<>();

    @OneToMany(mappedBy = "student")
    @OrderBy("id ASC")
    private List<Enrollment> enrollments = new ArrayList<>();

    protected User() {
    }

    public User(String name, String email, Role role) {
        update(name, email);
        this.role = role;
    }

    public void update(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public List<Course> getCoursesTaught() {
        return coursesTaught;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }
}
