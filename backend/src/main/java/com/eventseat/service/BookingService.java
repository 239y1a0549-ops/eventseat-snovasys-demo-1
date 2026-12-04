package com.eventseat.service;

import com.eventseat.model.*;
import com.eventseat.repo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;

@Service
public class BookingService {
 private final EventRepository events; private final HoldRepository holds; private final BookingRepository bookings;
 @Value("${app.hold.ttl-seconds:120}") private long ttl;
 public BookingService(EventRepository e,HoldRepository h,BookingRepository b){events=e;holds=h;bookings=b;}

 /*
  * Expiry is a guarded database state transition. Only the transaction that changes
  * HELD -> EXPIRED is allowed to return the quantity to inventory. This prevents two
  * concurrent sweepers from releasing the same hold twice.
  */
 @Transactional
 public void expireOldHolds(){
  Instant now=Instant.now();
  for(Hold h:holds.findExpired(now)){
   if(holds.expireIfDue(h.id,now)==1) events.release(h.event.id,h.quantity);
  }
 }

 @Scheduled(fixedDelay=5000)
 @Transactional
 public void scheduledExpiry(){expireOldHolds();}

 @Transactional
 public Hold createHold(Long eventId,AppUser user,int quantity){
  if(quantity<1 || quantity>20)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose between 1 and 20 seats");
  expireOldHolds();
  Event event=events.findById(eventId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Event not found"));
  // Atomic conditional UPDATE is the inventory gate; concurrent requests cannot
  // both decrement the final seat because PostgreSQL rechecks the WHERE predicate.
  int changed=events.reserve(eventId,quantity);
  if(changed!=1)throw new ResponseStatusException(HttpStatus.CONFLICT,"Not enough seats available");
  return holds.save(new Hold(event,user,quantity,Instant.now().plusSeconds(ttl)));
 }

 @Transactional
 public Booking confirm(Long holdId,AppUser user,String key){
  if(key==null || key.isBlank() || key.length()>120)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A valid Idempotency-Key header is required");
  var prior=bookings.findByUserIdAndIdempotencyKey(user.id,key);
  if(prior.isPresent())return prior.get();
  Hold hold=holds.findByIdAndUserId(holdId,user.id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Hold not found"));
  Instant now=Instant.now();
  // Guarded state transition arbitrates against expiry/cancellation in the database.
  if(holds.confirmIfActive(holdId,user.id,now)!=1)
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Hold expired or is no longer active");
  // Persist booking in the same transaction as the HELD -> CONFIRMED transition.
  try{return bookings.saveAndFlush(new Booking(hold.event,user,hold,key));}
  catch(DataIntegrityViolationException ex){
   // A conflicting transaction can win the unique-key race. Spring marks this
   // transaction rollback-only, so the existing booking is returned by the
   // controller-level retry path instead of swallowing the DB exception here.
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Confirmation raced; retry with the same Idempotency-Key");
  }
 }

 @Transactional
 public void cancelHold(Long id,AppUser user){
  Hold h=holds.findByIdAndUserId(id,user.id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Hold not found"));
  if(holds.cancelIfHeld(id,user.id)==1)events.release(h.event.id,h.quantity);
  else throw new ResponseStatusException(HttpStatus.CONFLICT,"Only active holds can be cancelled");
 }

 @Transactional
 public void cancelBooking(Long id,AppUser user){
  Booking b=bookings.findByIdAndUserId(id,user.id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Booking not found"));
  if(bookings.cancelIfActive(id,user.id)==1){
   b.hold.state=BookingState.CANCELLED;
   events.release(b.event.id,b.quantity);
  } else throw new ResponseStatusException(HttpStatus.CONFLICT,"Booking already cancelled");
 }
}
