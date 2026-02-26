package com.interactive_learning_portal.backend.authnotes.entity;
import com.interactive_learning_portal.backend.authnotes.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Users")
@Data@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id   // ✅ REQUIRED
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private UserStatus status;

    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified=false;
    private String fullName;
    private String profileImageUrl;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name="USER_ROLES",
            joinColumns=@JoinColumn(name="user_id"),
            inverseJoinColumns=@JoinColumn(name="role_id")
    )
    private Set<Role> roles = new HashSet<>();
}
