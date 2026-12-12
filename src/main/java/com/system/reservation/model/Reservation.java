package com.system.reservation.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter 
@Setter 
@Builder
public class Reservation {

    @Id 
    @GeneratedValue 
    private Long id;
    @Column(nullable = false)
    private LocalDate date;
    @Column(nullable = false)
    private LocalTime time;
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @ManyToOne
    private User user;

    @ManyToOne
    private Services service;

    public Reservation() {
    }

    public Reservation(LocalDate date, LocalTime time) {
        this.date = date;
        this.time = time;
    }

    public Reservation(Long id, LocalDate date, LocalTime time, Status status, User user, Services services){
        this.id = id;
        this.date = date;
        this.time = time;
        this.status = status;
        this.user = user;
        this.service = services;
    }

    public enum Status {
        PENDING,
        CONFIRMED,
        CANCELLED,
        COMPLETED
    }
}
