package com.eventseat.web;

import com.eventseat.model.*;
import com.eventseat.repo.*;
import com.eventseat.security.JwtService;
import com.eventseat.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {
 private final UserRepository users; private final EventRepository events; private final HoldRepository holds;
 private final BookingRepository bookings; private final PasswordEncoder encoder; private final JwtService jwt; private final BookingService service;
 public ApiController(UserRepository u,EventRepository e,HoldRepository h,BookingRepository b,PasswordEncoder p,JwtService j,BookingService s){
  users=u;events=e;holds=h;bookings=b;encoder=p;jwt=j;service=s;
 }
 public record RegisterRequest(@NotBlank String name,@Email @NotBlank String email,@Size(min=8) String password){}
 public record LoginRequest(@Email String email,@NotBlank String password){}
 public record EventRequest(@NotBlank String title,String description,@NotBlank String venue,@NotNull Instant startsAt,@Min(1) @Max(100000) int capacity){}
 public record HoldRequest(@Min(1) @Max(20) int quantity){}
 public record AuthResponse(String token,String name,String email,String role){}
 public record EventResponse(Long id,String title,String description,String venue,Instant startsAt,int capacity,int availableSeats,String organizer){}
 public record HoldResponse(Long id,Long eventId,String eventTitle,int quantity,String state,Instant expiresAt){}
 public record BookingResponse(Long id,Long eventId,String eventTitle,int quantity,Instant createdAt,boolean cancelled){}
 private AppUser me(Authentication a){return users.findByEmail(a.getName()).orElseThrow();}
 @PostMapping("/auth/register") public AuthResponse register(@Valid @RequestBody RegisterRequest r){
  if(users.findByEmail(r.email().toLowerCase()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
  AppUser u=users.save(new AppUser(r.name(),r.email(),encoder.encode(r.password())));
  return new AuthResponse(jwt.generate(u),u.name,u.email,u.role.name());
 }
 @PostMapping("/auth/login") public AuthResponse login(@Valid @RequestBody LoginRequest r){
  AppUser u=users.findByEmail(r.email().toLowerCase()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
  if(!encoder.matches(r.password(),u.passwordHash))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
  return new AuthResponse(jwt.generate(u),u.name,u.email,u.role.name());
 }
 @GetMapping("/events") public List<EventResponse> list(){return events.findAllByOrderByStartsAtAsc().stream().map(this::eventDto).toList();}
 @GetMapping("/events/{id}") public EventResponse get(@PathVariable Long id){return eventDto(events.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)));}
 private EventResponse eventDto(Event e){return new EventResponse(e.id,e.title,e.description,e.venue,e.startsAt,e.capacity,e.availableSeats,e.organizer.name);}
 @PostMapping("/events") public EventResponse create(@Valid @RequestBody EventRequest r,Authentication a){
  AppUser u=me(a);Event e=events.save(new Event(r.title(),r.description(),r.venue(),r.startsAt(),r.capacity(),u));return eventDto(e);
 }
 @PostMapping("/events/{id}/holds") public HoldResponse hold(@PathVariable Long id,@Valid @RequestBody HoldRequest r,Authentication a){
  Hold h=service.createHold(id,me(a),r.quantity());return holdDto(h);
 }
 @PostMapping("/holds/{id}/confirm") public BookingResponse confirm(@PathVariable Long id,@RequestHeader("Idempotency-Key") String key,Authentication a){
  Booking b=service.confirm(id,me(a),key);return bookingDto(b);
 }
 @DeleteMapping("/holds/{id}") public ResponseEntity<Void> cancelHold(@PathVariable Long id,Authentication a){service.cancelHold(id,me(a));return ResponseEntity.noContent().build();}
 @DeleteMapping("/bookings/{id}") public ResponseEntity<Void> cancelBooking(@PathVariable Long id,Authentication a){service.cancelBooking(id,me(a));return ResponseEntity.noContent().build();}
 @GetMapping("/me/bookings") public Map<String,Object> mine(Authentication a){
  AppUser u=me(a);
  var hs=holds.findByUserIdOrderByCreatedAtDesc(u.id).stream().map(this::holdDto).toList();
  var bs=bookings.findByUserIdOrderByCreatedAtDesc(u.id).stream().map(this::bookingDto).toList();
  return Map.of("holds",hs,"bookings",bs);
 }
 private HoldResponse holdDto(Hold h){return new HoldResponse(h.id,h.event.id,h.event.title,h.quantity,h.state.name(),h.expiresAt);}
 private BookingResponse bookingDto(Booking b){return new BookingResponse(b.id,b.event.id,b.event.title,b.quantity,b.createdAt,b.cancelled);}
}
