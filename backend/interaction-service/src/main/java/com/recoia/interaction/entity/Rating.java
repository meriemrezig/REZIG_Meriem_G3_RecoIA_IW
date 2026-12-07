package com.recoia.interaction.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ratings", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "formation_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long formationId;

    @Column(nullable = false)
    private int score;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public Rating(Long userId, Long formationId) {
        this.userId = userId;
        this.formationId = formationId;
    }

    public void rate(int newScore, String newComment) {
        this.score = newScore;
        this.comment = newComment == null || newComment.isBlank() ? null : newComment.trim();
        this.updatedAt = Instant.now();
    }
}
