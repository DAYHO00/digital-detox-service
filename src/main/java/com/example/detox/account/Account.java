package com.example.detox.account;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false, unique = true, length = 40)
    String loginId;
    @Column(nullable = false, length = 100)
    String passwordHash;
    @Column(nullable = false, length = 40)
    String nickname;
    @Column(nullable = false)
    boolean shareFocus;

    protected Account() {}

    Account(String loginId, String passwordHash, String nickname) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
    }
}
