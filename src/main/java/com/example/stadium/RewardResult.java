package com.example.stadium;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One seat allocation produced by the rewarding process. */
@Entity
@Table(name = "reward_result")
public class RewardResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String preferredStand;
    private String seat;

    protected RewardResult() {
    }

    public RewardResult(Fan fan, String seat) {
        this.firstName = fan.getFirstName();
        this.lastName = fan.getLastName();
        this.email = fan.getEmail();
        this.phone = fan.getPhone();
        this.preferredStand = fan.getPreferredStand();
        this.seat = seat;
    }

    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPreferredStand() { return preferredStand; }
    public String getSeat() { return seat; }
}
