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

/** Retour sur une recommandation : « Me convient » (liked = true) ou « Ne me convient pas ». */
@Entity
@Table(name = "feedbacks", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "formation_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long formationId;

    @Column(nullable = false)
    private boolean liked;

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public Feedback(Long userId, Long formationId) {
        this.userId = userId;
        this.formationId = formationId;
    }

    public void answer(boolean value) {
        this.liked = value;
        this.updatedAt = Instant.now();
    }
}
