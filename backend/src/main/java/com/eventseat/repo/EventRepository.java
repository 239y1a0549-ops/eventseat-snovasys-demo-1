package com.eventseat.repo;
import com.eventseat.model.Event;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
public interface EventRepository extends JpaRepository<Event,Long>{
 List<Event> findAllByOrderByStartsAtAsc();
 @Modifying @Transactional
 @Query("update Event e set e.availableSeats=e.availableSeats-:qty where e.id=:id and e.availableSeats >= :qty")
 int reserve(@Param("id") Long id,@Param("qty") int qty);
 @Modifying @Transactional
 @Query("update Event e set e.availableSeats=e.availableSeats+:qty where e.id=:id")
 int release(@Param("id") Long id,@Param("qty") int qty);
}
