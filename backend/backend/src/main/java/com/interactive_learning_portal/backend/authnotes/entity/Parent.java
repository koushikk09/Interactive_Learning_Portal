package com.interactive_learning_portal.backend.authnotes.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name="parents")
@Data
public class Parent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}
