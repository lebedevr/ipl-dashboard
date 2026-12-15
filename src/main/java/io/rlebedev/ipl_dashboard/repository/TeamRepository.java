package io.rlebedev.ipl_dashboard.repository;

import org.springframework.data.repository.CrudRepository;
import io.rlebedev.ipl_dashboard.model.Team;

public interface TeamRepository extends CrudRepository<Team, Long> {
    Team findByTeamName(String teamName);
    
}
