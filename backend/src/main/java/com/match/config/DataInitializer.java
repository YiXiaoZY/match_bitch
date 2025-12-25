package com.match.config;

import com.match.domain.MatchStatus;
import com.match.entity.Match;
import com.match.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.stream.IntStream;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final MatchRepository matchRepository;

    @Bean
    public CommandLineRunner seedMatches() {
        return args -> {
            // Check and create round 1 and 2 matches if they don't exist
            for (int round = 1; round <= 2; round++) {
                final int roundNum = round; // Make effectively final for lambda
                long count = matchRepository.findByRoundOrderBySlot(roundNum).size();
                if (count == 0) {
                    matchRepository.save(Match.builder().round(roundNum).slot(0).status(MatchStatus.SCHEDULED).build());
                    IntStream.rangeClosed(1, 10).forEach(slot -> matchRepository.save(
                            Match.builder()
                                    .round(roundNum)
                                    .slot(slot)
                                    .status(MatchStatus.SCHEDULED)
                                    .build()));
                }
            }
            // Check and create playoff matches (round 3, 4, 5) if they don't exist
            for (int round = 3; round <= 5; round++) {
                long count = matchRepository.findByRoundOrderBySlot(round).size();
                if (count == 0) {
                    if (round == 3) {
                        // Round 3: 4 quarterfinal matches
                        IntStream.rangeClosed(1, 4).forEach(slot -> matchRepository.save(
                                Match.builder().round(3).slot(slot).status(MatchStatus.SCHEDULED).build()));
                    } else if (round == 4) {
                        // Round 4: 2 semifinal matches
                        IntStream.rangeClosed(1, 2).forEach(slot -> matchRepository.save(
                                Match.builder().round(4).slot(slot).status(MatchStatus.SCHEDULED).build()));
                    } else if (round == 5) {
                        // Round 5: 2 matches (final + 3rd place)
                        IntStream.rangeClosed(1, 2).forEach(slot -> matchRepository.save(
                                Match.builder().round(5).slot(slot).status(MatchStatus.SCHEDULED).build()));
                    }
                }
            }
        };
    }
}

