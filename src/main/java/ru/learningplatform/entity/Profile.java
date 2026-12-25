package ru.learningplatform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "profiles")
public class Profile extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 2000)
    private String bio;

    protected Profile() {
    }

    public Profile(User user, String bio) {
        this.user = user;
        this.bio = bio;
    }

    public void update(String bio) {
        this.bio = bio;
    }

    public User getUser() {
        return user;
    }

    public String getBio() {
        return bio;
    }
}
