import { React, useEffect, useState } from "react";

export const MatchDetailsCard = ({match}) => {
    if (!match) return null;
    return (
        <div className="MatchDetailsCard">
            <h3>Latest Matches</h3>
            <h4>Match Details </h4>
            <h4>{match.team1} vs {match.team2}</h4>
        </div>
    );
}
