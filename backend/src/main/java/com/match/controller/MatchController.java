package com.match.controller;

import com.match.dto.SubmitResultRequest;
import com.match.dto.UpdateMatchTeamsRequest;
import com.match.entity.Match;
import com.match.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracks/robot/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    @GetMapping
    public ResponseEntity<List<Match>> list(@RequestParam("round") Integer round) {
        return ResponseEntity.ok(matchService.findByRound(round));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Match> updateTeams(@PathVariable Long id, @RequestBody UpdateMatchTeamsRequest req) {
        return ResponseEntity.ok(matchService.updateMatchTeams(id, req.getHomeTeamId(), req.getAwayTeamId(), req.getByeTeamId()));
    }

    @PutMapping("/{id}/result")
    public ResponseEntity<Match> submitResult(@PathVariable Long id, @RequestBody SubmitResultRequest req) {
        return ResponseEntity.ok(matchService.submitResult(id, req.getHomeScore(), req.getAwayScore()));
    }

    @PostMapping("/clear")
    public ResponseEntity<Void> clearRound(@RequestParam("round") Integer round) {
        matchService.clearRound(round);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/bye")
    public ResponseEntity<Void> grantBye(@PathVariable Long id) {
        matchService.grantByePoints(id);
        return ResponseEntity.ok().build();
    }
}

