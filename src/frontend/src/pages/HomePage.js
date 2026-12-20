import { React, useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { MatchDetailsCard } from '../components/MatchDetailsCard';
import { MatchSmallCard } from '../components/MatchSmallCard';
import { TeamTile } from '../components/TeamTile';
import { PieChart } from 'react-minimal-pie-chart';

import './TeamPage.scss';
import './HomePage.scss';

export const HomePage = () => {

    const [teams, setTeams] = useState([]);

    useEffect(
        () => {
            const fetchAllTeams = async () => {
                const response = await fetch(`http://localhost:8080/team`);
                const data = await response.json();
                setTeams(data);
            }
            fetchAllTeams();
        }, []
    );

    return (
        <div className="HomePage">
            <div className="header-section">
                <h1 className="app-name">Score Dashboard</h1>
            </div>
            <div className="team-grid">
                { teams.map(team => <TeamTile teamName={team.teamName} />) }
            </div>
        </div>
    );
}
