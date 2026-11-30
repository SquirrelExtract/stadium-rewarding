package com.example.stadium;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One fan's preference record (fan-level data; summaries are computed from these). */
@Entity
@Table(name = "fan")
public class Fan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    /** STU, EDU, MLT or OTH. */
    private String firstOccupation;
    /** EAST, WEST, SOUTH or NORTH. */
    private String preferredStand;
    private LocalDateTime reservationTime;

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getFirstOccupation() { return firstOccupation; }
    public void setFirstOccupation(String firstOccupation) { this.firstOccupation = firstOccupation; }
    public String getPreferredStand() { return preferredStand; }
    public void setPreferredStand(String preferredStand) { this.preferredStand = preferredStand; }
    public LocalDateTime getReservationTime() { return reservationTime; }
    public void setReservationTime(LocalDateTime reservationTime) { this.reservationTime = reservationTime; }
}
