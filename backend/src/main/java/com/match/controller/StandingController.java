package com.match.controller;

import com.match.domain.Track;
import com.match.dto.UpdateStandingRequest;
import com.match.entity.Standing;
import com.match.service.StandingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracks")
@RequiredArgsConstructor
public class StandingController {

    private final StandingService standingService;

    @GetMapping("/{track}/standings")
    public ResponseEntity<List<Standing>> standings(@PathVariable("track") Track track) {
        return ResponseEntity.ok(standingService.standingsByTrack(track));
    }

    @PutMapping("/{track}/standings/{teamId}")
    public ResponseEntity<Standing> updateStanding(@PathVariable("track") Track track,
                                                   @PathVariable Long teamId,
                                                   @RequestBody UpdateStandingRequest req) {
        return ResponseEntity.ok(standingService.updatePoints(teamId, track, req.getPoints()));
    }

    @PostMapping("/init-standings")
    public ResponseEntity<List<Standing>> initStandings(@RequestParam(value = "track", required = false) Track track) {
        if (track != null) {
            return ResponseEntity.ok(standingService.initTrack(track));
        }
        // initialize all tracks and return ROBOT by default
        for (Track t : Track.values()) {
            standingService.initTrack(t);
        }
        return ResponseEntity.ok(standingService.initTrack(Track.ROBOT));
    }

    @GetMapping("/{track}/standings/top8")
    public ResponseEntity<List<Standing>> top8(@PathVariable("track") Track track) {
        return ResponseEntity.ok(standingService.getTop8(track));
    }
}

