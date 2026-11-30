package com.example.stadium;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class RewardServiceTest {

    private final FanRepository fanRepository = mock(FanRepository.class);
    private final RewardResultRepository resultRepository = mock(RewardResultRepository.class);

    private Fan fan(String first, String occupation, String stand, int minute) {
        Fan f = new Fan();
        f.setFirstName(first);
        f.setLastName("Test");
        f.setFirstOccupation(occupation);
        f.setPreferredStand(stand);
        f.setReservationTime(LocalDateTime.of(2024, 4, 11, 8, minute));
        return f;
    }

    @SuppressWarnings("unchecked")
    private List<RewardResult> run(String stand, List<String> seats, List<Fan> fans) {
        StadiumProperties props = new StadiumProperties(
                List.of(new StadiumProperties.Stand(stand, BigDecimal.TEN, seats)));
        when(fanRepository.findByPreferredStandIgnoreCase(stand)).thenReturn(fans);
        new RewardService(props, fanRepository, resultRepository).runRewardingProcess();
        ArgumentCaptor<List<RewardResult>> captor = ArgumentCaptor.forClass(List.class);
        verify(resultRepository).saveAll(captor.capture());
        return captor.getValue();
    }

    @Test
    void eastGivesSeatsToEarliestReservationsInOrder() {
        List<RewardResult> results = run("East", List.of("E001", "E002", "E003"), List.of(
                fan("Late", "STU", "EAST", 50), fan("First", "STU", "EAST", 1),
                fan("Third", "STU", "EAST", 30), fan("Second", "STU", "EAST", 10),
                fan("Fourth", "STU", "EAST", 40)));
        assertEquals(3, results.size());
        assertEquals("First", results.get(0).getFirstName());
        assertEquals("E001", results.get(0).getSeat());
        assertEquals("Second", results.get(1).getFirstName());
        assertEquals("Third", results.get(2).getFirstName());
    }

    @Test
    void southNeverAssignsMoreSeatsThanReserved() {
        List<Fan> fans = new java.util.ArrayList<>();
        for (int i = 0; i < 8; i++) {
            fans.add(fan("F" + i, "STU", "SOUTH", i));
        }
        List<RewardResult> results = run("South", List.of("S101", "S102", "S103", "S104", "S105"), fans);
        assertEquals(5, results.size());
        assertEquals(5, results.stream().map(RewardResult::getSeat).distinct().count());
        assertEquals(5, results.stream().map(RewardResult::getFirstName).distinct().count());
    }

    @Test
    void northFillsAllSeatsFromEligibleFans() {
        List<Fan> fans = new java.util.ArrayList<>();
        for (int i = 0; i < 8; i++) {
            fans.add(fan("F" + i, i < 3 ? "MLT" : "STU", "NORTH", i));
        }
        List<RewardResult> results = run("North", List.of("N601", "N602", "N603", "N604", "N605"), fans);
        assertEquals(5, results.size());
        assertEquals(5, results.stream().map(RewardResult::getFirstName).distinct().count());
    }

    @Test
    void everyFanWinsWhenSeatsOutnumberFans() {
        List<RewardResult> results = run("West", List.of("W501", "W502", "W503"),
                List.of(fan("Only", "STU", "WEST", 1)));
        assertEquals(1, results.size());
        verify(resultRepository).deleteAllInBatch();
        verify(resultRepository).saveAll(anyList());
    }
}
