package com.match.service;

import com.match.domain.MatchStatus;
import com.match.domain.Track;
import com.match.entity.Match;
import com.match.entity.Standing;
import com.match.entity.Team;
import com.match.repository.MatchRepository;
import com.match.repository.StandingRepository;
import com.match.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final StandingRepository standingRepository;

    @Transactional(readOnly = true)
    public List<Match> findByRound(Integer round) {
        return matchRepository.findByRoundOrderBySlot(round);
    }

    @Transactional
    public Match updateMatchTeams(Long id, Long homeTeamId, Long awayTeamId, Long byeTeamId) {
        Match match = matchRepository.findById(id).orElseThrow();
        if (match.getStatus() == MatchStatus.FINISHED) {
            throw new IllegalStateException("Match already finished, cannot edit teams");
        }
        match.setHomeTeam(homeTeamId != null ? teamRepository.findById(homeTeamId).orElseThrow() : null);
        match.setAwayTeam(awayTeamId != null ? teamRepository.findById(awayTeamId).orElseThrow() : null);
        match.setByeTeam(byeTeamId != null ? teamRepository.findById(byeTeamId).orElseThrow() : null);
        return matchRepository.save(match);
    }

    @Transactional
    public Match submitResult(Long id, Integer homeScore, Integer awayScore) {
        Match match = matchRepository.findById(id).orElseThrow();
        if (match.getByeTeam() != null) {
            // bye already handled separately
            return match;
        }
        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setStatus(MatchStatus.FINISHED);
        matchRepository.save(match);

        if (match.getRound() != null && match.getRound() <= 2) {
            applyPoints(match.getHomeTeam(), match.getAwayTeam(), homeScore, awayScore);
        }
        return match;
    }

    @Transactional
    public void clearRound(Integer round) {
        List<Match> list = matchRepository.findByRoundOrderBySlot(round);
        for (Match m : list) {
            m.setHomeTeam(null);
            m.setAwayTeam(null);
            m.setByeTeam(null);
            m.setHomeScore(null);
            m.setAwayScore(null);
            m.setStatus(MatchStatus.SCHEDULED);
        }
        matchRepository.saveAll(list);
        recalcStandings(Track.ROBOT);
    }

    @Transactional
    public void grantByePoints(Long matchId) {
        Match match = matchRepository.findById(matchId).orElseThrow();
        Team bye = match.getByeTeam();
        if (bye == null) {
            return;
        }
        addPoints(bye, Track.ROBOT, 3, 1, 0, 0);
        match.setStatus(MatchStatus.FINISHED);
        matchRepository.save(match);
    }

    @Transactional
    public void recalcStandings(Track track) {
        // reset all standings for the track
        List<Team> teams = teamRepository.findByTrack(track);
        teams.forEach(team -> {
            Standing st = standingRepository.findByTeamAndTrack(team, track).orElseGet(() -> Standing.builder()
                    .team(team)
                    .track(track)
                    .points(0)
                    .wins(0)
                    .draws(0)
                    .losses(0)
                    .roundsPlayed(0)
                    .build());
            st.setPoints(0);
            st.setWins(0);
            st.setDraws(0);
            st.setLosses(0);
            st.setRoundsPlayed(0);
            standingRepository.save(st);
        });

        // re-apply finished matches
        List<Match> matches = matchRepository.findAll();
        for (Match match : matches) {
            if (match.getStatus() != MatchStatus.FINISHED) {
                continue;
            }
            if (match.getByeTeam() != null) {
                addPoints(match.getByeTeam(), track, 3, 1, 0, 0);
                continue;
            }
            applyPoints(match.getHomeTeam(), match.getAwayTeam(), match.getHomeScore(), match.getAwayScore());
        }
    }

    private void applyPoints(Team home, Team away, Integer homeScore, Integer awayScore) {
        if (home == null || away == null) {
            return;
        }
        if (homeScore == null || awayScore == null) {
            return;
        }
        if (homeScore.equals(awayScore)) {
            addPoints(home, Track.ROBOT, 1, 0, 1, 0);
            addPoints(away, Track.ROBOT, 1, 0, 1, 0);
            return;
        }
        if (homeScore > awayScore) {
            addPoints(home, Track.ROBOT, 3, 1, 0, 0);
            addPoints(away, Track.ROBOT, 0, 0, 0, 1);
        } else {
            addPoints(home, Track.ROBOT, 0, 0, 0, 1);
            addPoints(away, Track.ROBOT, 3, 1, 0, 0);
        }
    }

    private void addPoints(Team team, Track track, int pts, int win, int draw, int loss) {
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
        standing.setPoints(standing.getPoints() + pts);
        standing.setWins(standing.getWins() + win);
        standing.setDraws(standing.getDraws() + draw);
        standing.setLosses(standing.getLosses() + loss);
        standing.setRoundsPlayed(standing.getRoundsPlayed() + 1);
        standingRepository.save(standing);
    }
}

