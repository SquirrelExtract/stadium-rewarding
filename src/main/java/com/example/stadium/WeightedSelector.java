package com.example.stadium;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;

/**
 * Weighted random selection without replacement.
 *
 * Each round draws one winner from the remaining pool. A candidate's chance in a
 * round is weight / (sum of weights of everyone still in the pool). The winner is
 * removed, so nobody can win two seats, and the next round uses the new total.
 */
public final class WeightedSelector {

    private WeightedSelector() {
    }

    public static <T> List<T> draw(List<T> candidates, ToDoubleFunction<T> weight, int count, Random random) {
        List<T> pool = new ArrayList<>(candidates);
        List<T> winners = new ArrayList<>();

        while (winners.size() < count && !pool.isEmpty()) {
            double total = 0;
            for (T c : pool) {
                total += weight.applyAsDouble(c);
            }

            // Pick a random point on a line whose length is the total weight,
            // then walk the pool until the running sum passes that point.
            double target = random.nextDouble() * total;
            double running = 0;
            int pick = pool.size() - 1; // fallback guards against rounding error
            for (int i = 0; i < pool.size(); i++) {
                running += weight.applyAsDouble(pool.get(i));
                if (target < running) {
                    pick = i;
                    break;
                }
            }
            winners.add(pool.remove(pick));
        }
        return winners;
    }
}
