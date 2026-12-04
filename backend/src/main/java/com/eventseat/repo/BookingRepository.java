package com.eventseat.repo;
import com.eventseat.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;\nimport org.springframework.data.jpa.repository.Modifying;\nimport org.springframework.data.jpa.repository.Query;\nimport org.springframework.data.repository.query.Param;
import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,Long>{
 Optional<Booking> findByUserIdAndIdempotencyKey(Long userId,String key);
 Optional<Booking> findByIdAndUserId(Long id,Long userId);
 List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
 @Modifying
 @Query("update Booking b set b.cancelled=true where b.id=:id and b.user.id=:userId and b.cancelled=false")
 int cancelIfActive(@Param("id") Long id,@Param("userId") Long userId);
}
