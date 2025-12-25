package com.match.repository;

import com.match.domain.Track;
import com.match.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByTrack(Track track);

    @Query("select t from Team t where t.track = :track order by t.points desc, t.id desc")
    List<Team> findByTrackOrder(@Param("track") Track track);
}

