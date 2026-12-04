package com.eventseat.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="events")
public class Event {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String title;
 @Column(length=2000) public String description;
 @Column(nullable=false) public String venue;
 @Column(nullable=false) public Instant startsAt;
 @Column(nullable=false) public Integer capacity;
 @Column(nullable=false) public Integer availableSeats;
 @ManyToOne(optional=false) public AppUser organizer;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 protected Event(){}
 public Event(String title,String description,String venue,Instant startsAt,int capacity,AppUser organizer){
  this.title=title;this.description=description;this.venue=venue;this.startsAt=startsAt;
  this.capacity=capacity;this.availableSeats=capacity;this.organizer=organizer;
 }
}
