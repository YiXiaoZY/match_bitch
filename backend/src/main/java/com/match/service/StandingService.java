package com.match.service;

import com.match.domain.Track;
import com.match.entity.Standing;
import com.match.entity.Team;
import com.match.repository.StandingRepository;
import com.match.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StandingService {

    private final StandingRepository standingRepository;
    private final TeamRepository teamRepository;

    @Transactional(readOnly = true)
    public List<Standing> standingsByTrack(Track track) {
        initTrackIfMissing(track);
        return standingRepository.findOrderedByTrack(track);
    }

    @Transactional
    public Standing updatePoints(Long teamId, Track track, Integer points) {
        Team team = teamRepository.findById(teamId).orElseThrow();
        Standing standing = standingRepository.findByTeamAndTrack(team, track)
                .orElseGet(() -> Standing.builder()
                        .team(team)
                        .track(track)
                        .points(0)
                        .wins(0)
                        .draws(0)
                        .losses(0)
                        .roundsPlayed(0)
                        .build());
        standing.setPoints(points);
        return standingRepository.save(standing);
    }

    @Transactional
    public List<Standing> initTrack(Track track) {
        List<Team> teams = teamRepository.findByTrack(track);
        teams.forEach(team -> standingRepository.findByTeamAndTrack(team, track).orElseGet(() -> Standing.builder()
                .team(team)
                .track(track)
                .points(0)
                .wins(0)
                .draws(0)
                .losses(0)
                .roundsPlayed(0)
                .build()));
        // reset all to zero
        teams.forEach(team -> standingRepository.findByTeamAndTrack(team, track).ifPresent(st -> {
            st.setPoints(0);
            st.setWins(0);
            st.setDraws(0);
            st.setLosses(0);
            st.setRoundsPlayed(0);
            standingRepository.save(st);
        }));
        return standingRepository.findOrderedByTrack(track);
    }

    private void initTrackIfMissing(Track track) {
        List<Team> teams = teamRepository.findByTrack(track);
        teams.forEach(team -> standingRepository.findByTeamAndTrack(team, track).orElseGet(() -> standingRepository.save(
                Standing.builder()
                        .team(team)
                        .track(track)
                        .points(0)
                        .wins(0)
                        .draws(0)
                        .losses(0)
                        .roundsPlayed(0)
                        .build())));
    }

    @Transactional(readOnly = true)
    public List<Standing> getTop8(Track track) {
        initTrackIfMissing(track);
        List<Standing> all = standingRepository.findOrderedByTrack(track);
        return all.stream().limit(8).toList();
    }
}

