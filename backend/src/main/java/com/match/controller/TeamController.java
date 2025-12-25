package com.match.controller;

import com.match.domain.Track;
import com.match.dto.UpdateTeamPointsRequest;
import com.match.entity.Team;
import com.match.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamRepository teamRepository;

    @GetMapping
    public ResponseEntity<List<Team>> list(@RequestParam(value = "track", required = false) Track track) {
        if (track == null) {
            return ResponseEntity.ok(teamRepository.findAll());
        }
        return ResponseEntity.ok(teamRepository.findByTrackOrder(track));
    }

    @PostMapping
    public ResponseEntity<Team> create(@RequestBody Team team) {
        return ResponseEntity.ok(teamRepository.save(team));
    }

    @PutMapping("/{id}/points")
    public ResponseEntity<Team> updatePoints(@PathVariable Long id, @RequestBody UpdateTeamPointsRequest req) {
        Team team = teamRepository.findById(id).orElseThrow();
        team.setPoints(req.getPoints() == null ? 0 : req.getPoints());
        return ResponseEntity.ok(teamRepository.save(team));
    }

    @PostMapping("/reset-points")
    public ResponseEntity<Void> resetPoints(@RequestParam(value = "track", required = false) Track track) {
        List<Team> teams = track == null ? teamRepository.findAll() : teamRepository.findByTrack(track);
        teams.forEach(t -> t.setPoints(0));
        teamRepository.saveAll(teams);
        return ResponseEntity.ok().build();
    }
}

