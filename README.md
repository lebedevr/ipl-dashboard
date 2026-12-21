<div align="center">

# 🏏 IPL Dashboard

**A full-stack dashboard for exploring Indian Premier League match history, from 2008 to 2020.**

Browse every franchise, see its win/loss record at a glance, check its latest results, and go through its matches season by season.

[![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Batch](https://img.shields.io/badge/Spring%20Batch-ETL-6DB33F?logo=spring&logoColor=white)](https://spring.io/projects/spring-batch)
[![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)](https://react.dev/)
[![Sass](https://img.shields.io/badge/Sass-SCSS-CC6699?logo=sass&logoColor=white)](https://sass-lang.com/)
[![HSQLDB](https://img.shields.io/badge/DB-HSQLDB-003B57)](https://hsqldb.org/)

</div>

---

## ✨ Features

- **Team overview**: a home page with a tile for every IPL franchise.
- **Team page**: a win/loss pie chart, the latest match in detail, and the three before it as compact cards.
- **Season browser**: pick any year from 2008 to 2020 and see every match the team played that season.
- **Match details**: opponent, date, venue, result margin, player of the match, and umpires. Wins and losses are color-coded.
- **Data loads on startup**: Spring Batch reads 815 matches from a CSV into an in-memory database and works out each team's totals.
- **One deployable**: the React build is served by Spring Boot, so the whole app runs as a single JAR.

## 🏗️ Architecture

```mermaid
flowchart LR
    CSV[(match-data.csv)] -->|read| Reader[FlatFileItemReader]
    subgraph Batch["Spring Batch job (runs on startup)"]
        Reader --> Processor[MatchDataProcessor]
        Processor --> Writer[JdbcBatchItemWriter]
        Writer --> Listener[JobCompletionListener<br/>computes team totals]
    end
    Writer --> DB[(HSQLDB<br/>in-memory)]
    Listener --> DB
    DB --> Repo[JPA repositories]
    Repo --> API[TeamController<br/>REST API]
    API -->|JSON| UI[React SPA]
```

1. **Load.** On startup a Spring Batch job reads `match-data.csv` in chunks. `MatchDataProcessor` maps each row to a `Match` entity, and the rows are written to HSQLDB.
2. **Aggregate.** When the job completes, `JobCompletionNotificationListener` counts matches and wins per team and saves a `Team` record for each one.
3. **Serve.** `TeamController` exposes the data as a REST API, and the React frontend calls it.

## 🧰 Tech Stack

| Layer      | Technology |
|------------|------------|
| Backend    | Java 25, Spring Boot 4.2 (Web MVC, Data JPA, Batch, Actuator) |
| Database   | HSQLDB (in-memory) |
| Frontend   | React 19, React Router 7, Sass, `react-minimal-pie-chart` |
| Build      | Maven (wrapper included), Create React App |

## 🚀 Getting Started

### Prerequisites

- **JDK 25** or newer
- **Node.js 18+** and npm (only needed to work on the frontend)

### Run the whole app

A production build of the frontend is already committed to `src/main/resources/public`, so the backend serves the UI as is:

```bash
git clone https://github.com/lebedevr/ipl-dashboard.git
cd ipl-dashboard
./mvnw spring-boot:run
```

Then open **http://localhost:8080**.

### Build an executable JAR

```bash
./mvnw clean package
java -jar target/ipl-dashboard-0.0.1-SNAPSHOT.jar
```

### Frontend development

To get hot reload, run the React dev server alongside the backend:

```bash
cd src/frontend
npm install
```

In `src/frontend/.env`, point the API at the backend:

```env
REACT_APP_API_ROOT_URL=http://localhost:8080
```

```bash
npm start        # dev server at http://localhost:3000
```

When you are done, clear `REACT_APP_API_ROOT_URL` again so the build uses relative URLs, then rebuild. The `build` script copies the output into Spring Boot's static resources for you:

```bash
npm run build    # builds and copies to src/main/resources/public
```

#### Environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `REACT_APP_API_ROOT_URL` | *(empty)* | Base URL of the API. Leave empty when Spring Boot serves the frontend. |
| `REACT_APP_DATA_START_YEAR` | `2008` | First season shown in the year selector. |
| `REACT_APP_DATA_END_YEAR` | `2020` | Last season shown, and the default season for the "More >>" link. |

## 📡 REST API

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/team` | All teams with their total matches and wins |
| `GET` | `/team/{teamName}` | One team, with its 4 most recent matches |
| `GET` | `/team/{teamName}/matches?year={year}` | Every match the team played in the given season, newest first |

**Example**

```bash
curl "http://localhost:8080/team/Mumbai%20Indians"
```

```json
{
  "id": 3,
  "teamName": "Mumbai Indians",
  "totalMatches": 203,
  "totalWins": 120,
  "matches": [
    {
      "id": 1237181,
      "city": "Dubai",
      "date": "2020-11-10",
      "playerOfMatch": "TA Boult",
      "venue": "Dubai International Cricket Stadium",
      "team1": "Delhi Capitals",
      "team2": "Mumbai Indians",
      "matchWinner": "Mumbai Indians",
      "result": "wickets",
      "resultMargin": "5"
    }
  ]
}
```

> Values are for illustration only. The real response contains all match fields.

## 🗺️ Frontend Routes

The app uses hash routing, so deep links work without any server-side configuration.

| Route | Page |
|-------|------|
| `/#/` | Home: a grid of all teams |
| `/#/teams/:teamName` | Team page: win/loss chart and latest matches |
| `/#/teams/:teamName/matches/:year` | Every match the team played in a season |

## 📁 Project Structure

```
ipl-dashboard/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/io/rlebedev/ipl_dashboard/
│   │   │   ├── IplDashboardApplication.java
│   │   │   ├── controller/      # REST endpoints
│   │   │   ├── data/            # Spring Batch config, processor, job listener
│   │   │   ├── model/           # JPA entities: Match, Team
│   │   │   └── repository/      # Spring Data repositories
│   │   └── resources/
│   │       ├── match-data.csv   # IPL match dataset (2008–2020)
│   │       ├── application.properties
│   │       └── public/          # Compiled React app served by Spring Boot
│   ├── frontend/                # React source
│   │   └── src/
│   │       ├── pages/           # HomePage, TeamPage, MatchPage
│   │       └── components/      # TeamTile, MatchDetailsCard, MatchSmallCard, YearSelector
│   └── test/
```

## 📊 Dataset

`match-data.csv` has one row per IPL match from the 2008–2020 seasons: date, city, venue, both teams, the toss, the winner, the result margin, the player of the match, and the umpires.

## 🤝 Contributing

Contributions are welcome. Fork the repo, create a feature branch, and open a pull request.

---

<div align="center">

Built with ☕ Spring Boot and ⚛️ React

</div>
