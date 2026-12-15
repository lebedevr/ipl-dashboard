package io.rlebedev.ipl_dashboard.data;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.stereotype.Component;

import io.rlebedev.ipl_dashboard.model.Team;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@Component
public class JobCompletionNotificationListener implements JobExecutionListener {

	private static final Logger log = LoggerFactory.getLogger(JobCompletionNotificationListener.class);

	private final EntityManager em;

	public JobCompletionNotificationListener(EntityManager em) {
		this.em = em;
	}

	@Override
	@Transactional
	public void afterJob(JobExecution jobExecution) {
		if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
			log.info("!!! JOB FINISHED! Time to verify the results");

			Map<String, Team> teamData = new HashMap<>();

			em.createQuery("SELECT m.team1, count(*) FROM Match m group by m.team1", Object[].class)
					.getResultList()
					.forEach(record -> {
						String teamName = (String) record[0];
						long totalMatches = (long) record[1];
						Team team = new Team();
						team.setTeamName(teamName);
						team.setTotalMatches(totalMatches);
						teamData.put(teamName, team);
					});

			em.createQuery("SELECT m.team2, count(*) FROM Match m group by m.team2", Object[].class)
					.getResultList()
					.forEach(record -> {
						String teamName = (String) record[0];
						long totalMatches = (long) record[1];
						Team team = teamData.getOrDefault(teamName, new Team());
						team.setTeamName(teamName);
						team.setTotalMatches(team.getTotalMatches() + totalMatches);
						teamData.put(teamName, team);
					});

			em.createQuery("SELECT m.matchWinner, count(*) FROM Match m group by m.matchWinner", Object[].class)
					.getResultList()
					.forEach(record -> {
						String teamName = (String) record[0];
						if (teamName.equals("NA")) {
							return; // Skip if the match winner is "N/A"
						}
						long totalWins = (long) record[1];
						Team team = teamData.get(teamName);
						team.setTotalWins(totalWins);
						teamData.put(teamName, team);
					});

			teamData.values().forEach(team -> em.persist(team));

			em.createQuery("SELECT COUNT(m) FROM Match m", Long.class)
					.getResultList()
					.forEach(count -> log.info("Found <{}> matches in the database.", count));

			em.createQuery("SELECT t FROM Team t", Team.class)
					.getResultList()
					.forEach(team -> log.info("Found <{}> team in the database.", team));
		}
	}
}