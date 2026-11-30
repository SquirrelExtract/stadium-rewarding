package com.example.stadium;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class PreferenceService {

    private final StadiumProperties properties;
    private final FanRepository fanRepository;

    public PreferenceService(StadiumProperties properties, FanRepository fanRepository) {
        this.properties = properties;
        this.fanRepository = fanRepository;
    }

    /** Summary is computed from the fan-level records every time the page loads. */
    public List<StandSummary> getSummary() {
        return properties.stands().stream().map(s -> {
            int available = s.reservedSeats().size();
            int preferred = (int) fanRepository.countByPreferredStandIgnoreCase(s.position());
            // Earnings use the smaller of preferred and available seats.
            int billable = Math.min(preferred, available);
            BigDecimal earnings = s.discountPrice().multiply(BigDecimal.valueOf(billable));
            return new StandSummary(s.position(), available, preferred,
                    s.discountPrice(), earnings);
        }).toList();
    }
}
