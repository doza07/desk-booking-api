package com.doza.deskbooking.service;

import com.doza.deskbooking.domain.Desk;
import com.doza.deskbooking.exception.BookingConflictException;
import com.doza.deskbooking.repository.BookingRepository;
import com.doza.deskbooking.repository.DeskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
class BookingConcurrencyTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    @Autowired
    private BookingService bookingService;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private DeskRepository deskRepository;

    @BeforeEach
    void clean() {
        bookingRepository.deleteAll();
        deskRepository.deleteAll();
    }

    @Test
    void concurrentBookings_sameSlot_onlyOneShouldSucceed() throws Exception {
        Desk desk = deskRepository.save(new Desk("A1"));
        int threads = 10;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                go.await();
                try {
                    bookingService.create(desk.getId(), "user", at(10), at(12));
                    success.incrementAndGet();
                } catch (BookingConflictException ignored) {
                }
                return null;
            });
        }

        ready.await();
        go.countDown();
        pool.shutdown();
        pool.awaitTermination(30, TimeUnit.SECONDS);

        assertEquals(1, bookingRepository.count());
        assertEquals(1, success.get());
    }

    private static Instant at(int hour) {
        return Instant.parse("2026-12-10T%02d:00:00Z".formatted(hour));
    }
}
