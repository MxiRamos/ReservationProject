package com.system.reservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter 
@Setter 
@Builder
public class Services {

    @Id
    @GeneratedValue
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;
    @Column(nullable = false)
    private String description;

    public Services() {
    }

    public Services(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Services(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
}
