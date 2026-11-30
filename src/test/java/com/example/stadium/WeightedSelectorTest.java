package com.example.stadium;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class WeightedSelectorTest {

    private record Candidate(String name, double weight) {
    }

    @Test
    void neverPicksMoreThanSeatsOrTheSameFanTwice() {
        List<Candidate> pool = List.of(new Candidate("a", 0.8), new Candidate("b", 0.2),
                new Candidate("c", 0.2), new Candidate("d", 0.2), new Candidate("e", 0.8),
                new Candidate("f", 0.2));
        List<Candidate> winners = WeightedSelector.draw(pool, Candidate::weight, 5, new Random(1));
        assertEquals(5, winners.size());
        assertEquals(5, new HashSet<>(winners).size());
    }

    @Test
    void everyoneWinsWhenThereAreFewerFansThanSeats() {
        List<Candidate> pool = List.of(new Candidate("a", 0.8), new Candidate("b", 0.2));
        assertEquals(2, WeightedSelector.draw(pool, Candidate::weight, 5, new Random(1)).size());
    }

    @Test
    void emptyPoolGivesNoWinners() {
        assertTrue(WeightedSelector.draw(List.<Candidate>of(), Candidate::weight, 5, new Random(1)).isEmpty());
    }

    @Test
    void heavierWeightWinsMoreOften() {
        // One seat, one military fan (0.8) against one other fan (0.2): expect about 80% for the military fan.
        Candidate military = new Candidate("mlt", 0.8);
        Candidate other = new Candidate("oth", 0.2);
        Random random = new Random(42);
        int militaryWins = 0;
        int trials = 10000;
        for (int i = 0; i < trials; i++) {
            if (WeightedSelector.draw(List.of(military, other), Candidate::weight, 1, random).get(0) == military) {
                militaryWins++;
            }
        }
        double share = (double) militaryWins / trials;
        assertTrue(share > 0.77 && share < 0.83, "military share was " + share);
    }
}
