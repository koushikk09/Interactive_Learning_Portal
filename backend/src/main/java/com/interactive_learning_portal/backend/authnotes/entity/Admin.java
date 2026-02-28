package com.interactive_learning_portal.backend.authnotes.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "admins")
@Data
public class Admin {
    @Id
    private Long id;
    @OneToOne
    @JoinColumn
    private User user;
}
