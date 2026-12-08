package com.doza.deskbooking.repository;

import com.doza.deskbooking.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
        select count(b) > 0 from Booking b
        where b.desk.id = :deskId
          and b.startTime < :end
          and b.endTime > :start
        """)
    boolean hasOverlap(@Param("deskId") Long deskId,
                       @Param("start") Instant start,
                       @Param("end") Instant end);

    List<Booking> findByDeskIdOrderByStartTimeAsc(Long deskId);

    //    boolean existsByDeskIdAndStartTimeLessThanAndEndTimeGreaterThan(Long deskId, Instant end, Instant start);
}
