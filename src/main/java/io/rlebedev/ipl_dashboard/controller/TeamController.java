package io.rlebedev.ipl_dashboard.controller;

import org.springframework.web.bind.annotation.RestController;

import io.rlebedev.ipl_dashboard.model.Match;
import io.rlebedev.ipl_dashboard.model.Team;
import io.rlebedev.ipl_dashboard.repository.MatchRepository;
import io.rlebedev.ipl_dashboard.repository.TeamRepository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@CrossOrigin
public class TeamController {

    private TeamRepository teamRepository;
    private MatchRepository matchRepository;

    public TeamController(TeamRepository teamRepository, MatchRepository matchRepository) {
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
    }

    @GetMapping("/team/{teamName}")
    public Team getTeam(@PathVariable String teamName) {
        Team team = teamRepository.findByTeamName(teamName);
        team.setMatches(matchRepository.findLatestMatchesByTeam(teamName, 4));
        return team;
    }

    @GetMapping("/team/{teamName}/matches")
    public List<Match> getMatchesForTeam(@PathVariable String teamName, @RequestParam int year) {
        return matchRepository.getMatchesByTeamBetweenDates(
            teamName, 
            LocalDate.of(year, 1, 1), 
            LocalDate.of(year, 12, 31)
        );
    }

    @GetMapping("/team")
    public Iterable<Team> getAllTeams() {
        return teamRepository.findAll();
    }

}
