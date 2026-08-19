package com.mustafa.chatapp.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Entity
    @Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "phone_number"))
    public class User{
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "phone_number", nullable = false, unique = true)
        private String phoneNumber;

        @Column(name = "name")
        private String name;

        @Column(name = "verified", nullable = false)
        private boolean verified = false;

        @Column(name = "created_at", nullable = false)
        private LocalDateTime createdAt;

        @PrePersist
        protected void onCreate() {
            createdAt = LocalDateTime.now();
        }

        @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
        private List<Otp> otps;
}
