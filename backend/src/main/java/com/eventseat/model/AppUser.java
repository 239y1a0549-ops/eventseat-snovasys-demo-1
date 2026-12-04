package com.eventseat.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="app_users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false, unique=true) public String email;
 @Column(nullable=false) public String passwordHash;
 @Column(nullable=false) public String name;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public Role role = Role.CUSTOMER;
 @Column(nullable=false) public Instant createdAt = Instant.now();
 protected AppUser() {}
 public AppUser(String name,String email,String passwordHash){this.name=name;this.email=email.toLowerCase();this.passwordHash=passwordHash;}
}
