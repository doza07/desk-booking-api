package com.doza.deskbooking.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "desk_id", nullable = false)
    private Desk desk;

    @Column(name = "user_name", nullable = false)
    private String userName;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;


    protected Booking() {
    }

    public Booking(Desk desk, String userName, Instant startTime, Instant endTime) {
        this.desk = Objects.requireNonNull(desk, "desk");
        this.userName = Objects.requireNonNull(userName, "userName");

        Objects.requireNonNull(startTime, "startTime");
        Objects.requireNonNull(endTime, "endTime");

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("startTime must be before endTime");
        }
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public Long getId() {
        return id;
    }

    public Desk getDesk() {
        return desk;
    }

    public String getUserName() {
        return userName;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", desk=" + desk.getId() +
                ", userName='" + userName + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                '}';
    }
}
