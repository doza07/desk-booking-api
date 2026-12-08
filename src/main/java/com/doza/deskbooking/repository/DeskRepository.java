package com.doza.deskbooking.repository;

import com.doza.deskbooking.domain.Desk;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeskRepository extends JpaRepository<Desk, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Desk d where d.id = :id")
    Optional<Desk> findByIdForUpdate(@Param("id") Long id);
}
