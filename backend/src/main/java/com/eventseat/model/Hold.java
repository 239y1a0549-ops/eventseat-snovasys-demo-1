package com.eventseat.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="holds")
public class Hold {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Event event;
 @ManyToOne(optional=false) public AppUser user;
 @Column(nullable=false) public Integer quantity;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public BookingState state=BookingState.HELD;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 @Column(nullable=false) public Instant expiresAt;
 protected Hold(){}
 public Hold(Event event,AppUser user,int quantity,Instant expiresAt){this.event=event;this.user=user;this.quantity=quantity;this.expiresAt=expiresAt;}
}
