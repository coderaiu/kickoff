CREATE TABLE IF NOT EXISTS pitches (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    surface_type VARCHAR(20) NOT NULL CHECK (surface_type IN ('INDOOR', 'OUTDOOR')),
    capacity INT NOT NULL CHECK (capacity > 0),
    hourly_price DECIMAL(10,2) NOT NULL CHECK (hourly_price >= 0)
);

CREATE TABLE IF NOT EXISTS organizers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    role_title VARCHAR(60) NOT NULL,
    fee_per_game DECIMAL(10,2) NOT NULL CHECK (fee_per_game >= 0)
);

CREATE TABLE IF NOT EXISTS players (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    player_position VARCHAR(10) NOT NULL CHECK (player_position IN ('GK', 'DEF', 'MID', 'FWD')),
    squad_number INT NOT NULL CHECK (squad_number > 0),
    rating_tier VARCHAR(15) NOT NULL DEFAULT 'BRONZE' CHECK (rating_tier IN ('BRONZE', 'SILVER', 'GOLD')),
    CONSTRAINT uq_players_squad_number UNIQUE (squad_number)
);

CREATE TABLE IF NOT EXISTS games (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    pitch_id INT NOT NULL,
    organizer_id INT NOT NULL,
    game_date TIMESTAMP NOT NULL,
    max_players INT NOT NULL CHECK (max_players > 0),
    fee_per_player DECIMAL(10,2) NOT NULL CHECK (fee_per_player >= 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('OPEN', 'FULL', 'COMPLETED', 'CANCELLED')),
    team_a_score INT CHECK (team_a_score IS NULL OR team_a_score >= 0),
    team_b_score INT CHECK (team_b_score IS NULL OR team_b_score >= 0),
    CONSTRAINT fk_games_pitch FOREIGN KEY (pitch_id) REFERENCES pitches(id),
    CONSTRAINT fk_games_organizer FOREIGN KEY (organizer_id) REFERENCES organizers(id),
    CONSTRAINT chk_completed_scores CHECK (status <> 'COMPLETED' OR (team_a_score IS NOT NULL AND team_b_score IS NOT NULL)),
    CONSTRAINT chk_unplayed_scores CHECK (status = 'COMPLETED' OR (team_a_score IS NULL AND team_b_score IS NULL))
);

CREATE TABLE IF NOT EXISTS game_registrations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    game_id INT NOT NULL,
    player_id INT NOT NULL,
    reg_status VARCHAR(20) NOT NULL CHECK (reg_status IN ('JOINED', 'WAITLIST', 'CANCELLED')),
    paid BOOLEAN NOT NULL DEFAULT FALSE,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    goals_scored INT NOT NULL DEFAULT 0 CHECK (goals_scored >= 0),
    match_rating DOUBLE CHECK (match_rating IS NULL OR (match_rating >= 0.0 AND match_rating <= 10.0)),
    -- ON DELETE CASCADE is retained ONLY on fk_reg_game; COMPLETED games are blocked from deletion in GameService.
    CONSTRAINT fk_reg_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    -- Safe restrictive FK (no ON DELETE CASCADE): protects match history and active waitlists.
    CONSTRAINT fk_reg_player FOREIGN KEY (player_id) REFERENCES players(id),
    CONSTRAINT uq_game_player UNIQUE (game_id, player_id)
);
