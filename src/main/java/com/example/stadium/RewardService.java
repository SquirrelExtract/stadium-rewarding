package com.example.stadium;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RewardService {

    private static final double MILITARY_WEIGHT = 0.8;
    private static final double OTHER_WEIGHT = 0.2;

    private final StadiumProperties properties;
    private final FanRepository fanRepository;
    private final RewardResultRepository resultRepository;
    private final Random random = new Random();

    public RewardService(StadiumProperties properties, FanRepository fanRepository,
            RewardResultRepository resultRepository) {
        this.properties = properties;
        this.fanRepository = fanRepository;
        this.resultRepository = resultRepository;
    }

    /** Runs the rewarding process. Clicking Reward again clears the old result and redoes it. */
    @Transactional
    public void runRewardingProcess() {
        resultRepository.deleteAllInBatch();

        List<RewardResult> results = new ArrayList<>();
        for (StadiumProperties.Stand stand : properties.stands()) {
            List<Fan> fans = fanRepository.findByPreferredStandIgnoreCase(stand.position());
            List<String> seats = stand.reservedSeats();

            List<Fan> winners = switch (stand.position().toUpperCase()) {
                case "EAST", "WEST" -> firstComeFirstServed(fans, seats.size());
                case "SOUTH" -> randomDraw(fans, seats.size());
                case "NORTH" -> militaryPriorityDraw(fans, seats.size());
                default -> List.of();
            };

            // Winners are handed the stand's reserved seats in order.
            for (int i = 0; i < winners.size(); i++) {
                results.add(new RewardResult(winners.get(i), seats.get(i)));
            }
        }
        resultRepository.saveAll(results);
    }

    public List<RewardResult> getResults() {
        return resultRepository.findAll(Sort.by("preferredStand", "seat"));
    }

    /** East and West: earliest reservation times win. */
    private List<Fan> firstComeFirstServed(List<Fan> fans, int seatCount) {
        return fans.stream()
                .sorted(Comparator.comparing(Fan::getReservationTime))
                .limit(seatCount)
                .toList();
    }

    /** South: every fan has the same chance, so shuffle and take the first N. */
    private List<Fan> randomDraw(List<Fan> fans, int seatCount) {
        List<Fan> shuffled = new ArrayList<>(fans);
        Collections.shuffle(shuffled, random);
        return shuffled.stream().limit(seatCount).toList();
    }

    /** North: military fans carry weight 0.8, everyone else 0.2, drawn without replacement. */
    private List<Fan> militaryPriorityDraw(List<Fan> fans, int seatCount) {
        return WeightedSelector.draw(fans,
                fan -> "MLT".equalsIgnoreCase(fan.getFirstOccupation()) ? MILITARY_WEIGHT : OTHER_WEIGHT,
                seatCount, random);
    }
}
