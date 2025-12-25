package com.match.repository;

import com.match.domain.Track;
import com.match.entity.Standing;
import com.match.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StandingRepository extends JpaRepository<Standing, Long> {
    Optional<Standing> findByTeamAndTrack(Team team, Track track);

    @Query("select s from Standing s where s.track = :track order by s.points desc, s.team.id desc")
    List<Standing> findOrderedByTrack(@Param("track") Track track);
}

