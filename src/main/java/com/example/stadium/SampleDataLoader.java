package com.example.stadium;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Stand-in for Preference Gathering: loads sample fan preferences at startup
 * so the rewarding process has data to work with. Only runs if the table is empty.
 */
/** Skipped in the prod profile so production never receives sample fans. */
@Profile("!prod")
@Component
public class SampleDataLoader implements CommandLineRunner {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final FanRepository fanRepository;
    private final ObjectMapper mapper;

    public SampleDataLoader(FanRepository fanRepository, ObjectMapper mapper) {
        this.fanRepository = fanRepository;
        this.mapper = mapper;
    }

    public record SampleFan(String firstName, String lastName, String email, String phone,
            String firstOccupation, String preferredStand, String reservationTime) {
    }

    @Override
    public void run(String... args) throws Exception {
        if (fanRepository.count() > 0) {
            return;
        }
        try (InputStream in = new ClassPathResource("sample-preferences.json").getInputStream()) {
            List<SampleFan> samples = mapper.readValue(in,
                    mapper.getTypeFactory().constructCollectionType(List.class, SampleFan.class));
            for (SampleFan s : samples) {
                Fan fan = new Fan();
                fan.setFirstName(s.firstName());
                fan.setLastName(s.lastName());
                fan.setEmail(s.email());
                fan.setPhone(s.phone());
                fan.setFirstOccupation(s.firstOccupation());
                fan.setPreferredStand(s.preferredStand());
                fan.setReservationTime(LocalDateTime.parse(s.reservationTime(), TIME_FORMAT));
                fanRepository.save(fan);
            }
        }
    }
}
