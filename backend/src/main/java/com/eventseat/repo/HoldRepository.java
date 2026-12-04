package com.eventseat.repo;
import com.eventseat.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.*;
public interface HoldRepository extends JpaRepository<Hold,Long>{
 Optional<Hold> findByIdAndUserId(Long id,Long userId);
 List<Hold> findByUserIdOrderByCreatedAtDesc(Long userId);
 @Query("select h from Hold h where h.state=com.eventseat.model.BookingState.HELD and h.expiresAt <= :now")
 List<Hold> findExpired(@Param("now") Instant now);
 @Modifying
 @Query("update Hold h set h.state=com.eventseat.model.BookingState.EXPIRED where h.id=:id and h.state=com.eventseat.model.BookingState.HELD and h.expiresAt <= :now")
 int expireIfDue(@Param("id") Long id,@Param("now") Instant now);
 @Modifying
 @Query("update Hold h set h.state=com.eventseat.model.BookingState.CANCELLED where h.id=:id and h.user.id=:userId and h.state=com.eventseat.model.BookingState.HELD")
 int cancelIfHeld(@Param("id") Long id,@Param("userId") Long userId);
}
