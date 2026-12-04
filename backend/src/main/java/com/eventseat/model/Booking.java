package com.eventseat.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="bookings", uniqueConstraints=@UniqueConstraint(name="uk_booking_user_idempotency",columnNames={"user_id","idempotency_key"}))
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Event event;
 @ManyToOne(optional=false) public AppUser user;
 @OneToOne(optional=false) public Hold hold;
 @Column(nullable=false) public Integer quantity;
 @Column(name="idempotency_key",nullable=false,length=120) public String idempotencyKey;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 @Column(nullable=false) public boolean cancelled=false;
 protected Booking(){}
 public Booking(Event event,AppUser user,Hold hold,String key){this.event=event;this.user=user;this.hold=hold;this.quantity=hold.quantity;this.idempotencyKey=key;}
}
