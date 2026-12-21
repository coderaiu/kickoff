-- Pitches (IDs 1..3)
INSERT INTO pitches (name, surface_type, capacity, hourly_price) VALUES ('Arena A Futsal', 'INDOOR', 10, 2200.00);
INSERT INTO pitches (name, surface_type, capacity, hourly_price) VALUES ('Park Field 7', 'OUTDOOR', 14, 1800.00);
INSERT INTO pitches (name, surface_type, capacity, hourly_price) VALUES ('Central Dome', 'INDOOR', 14, 2500.00);

-- Organizers (IDs 1..2)
INSERT INTO organizers (name, phone, role_title, fee_per_game) VALUES ('Asan Zhorobaev', '+996 700 111 222', 'Lead Host', 500.00);
INSERT INTO organizers (name, phone, role_title, fee_per_game) VALUES ('Timur Bekov', '+996 555 333 444', 'Match Coordinator', 400.00);

-- Players (IDs 1..10, unique squad numbers)
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Daniyar Alimov', '+996 700 201 001', 'FWD', 9, 'GOLD');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Azamat Sydykov', '+996 700 201 002', 'MID', 8, 'SILVER');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Erlan Osmonov', '+996 700 201 003', 'DEF', 4, 'SILVER');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Bekzod Karimov', '+996 700 201 004', 'FWD', 11, 'GOLD');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Nurlan Toktosunov', '+996 700 201 005', 'GK', 1, 'BRONZE');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Maksat Ismailov', '+996 700 201 006', 'MID', 10, 'SILVER');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Diana Kadyrova', '+996 700 201 007', 'FWD', 7, 'BRONZE');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Taalay Jumabaev', '+996 700 201 008', 'DEF', 5, 'BRONZE');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Sanzhar Mamatov', '+996 700 201 009', 'MID', 14, 'BRONZE');
INSERT INTO players (name, phone, player_position, squad_number, rating_tier) VALUES ('Ruslan Abdykadyrov', '+996 700 201 010', 'GK', 17, 'BRONZE');

-- Games (IDs 1..4) - titles aligned with max_players
INSERT INTO games (title, pitch_id, organizer_id, game_date, max_players, fee_per_player, status, team_a_score, team_b_score)
VALUES ('Friday Night 3v3', 1, 1, TIMESTAMP '2026-12-25 19:00:00', 6, 350.00, 'FULL', NULL, NULL);

INSERT INTO games (title, pitch_id, organizer_id, game_date, max_players, fee_per_player, status, team_a_score, team_b_score)
VALUES ('Sunday Morning 5v5', 2, 2, TIMESTAMP '2026-12-27 10:00:00', 10, 250.00, 'OPEN', NULL, NULL);

INSERT INTO games (title, pitch_id, organizer_id, game_date, max_players, fee_per_player, status, team_a_score, team_b_score)
VALUES ('Midweek Indoor Derby', 3, 1, TIMESTAMP '2026-12-18 20:00:00', 6, 400.00, 'COMPLETED', 5, 3);

INSERT INTO games (title, pitch_id, organizer_id, game_date, max_players, fee_per_player, status, team_a_score, team_b_score)
VALUES ('New Year Kickoff', 2, 2, TIMESTAMP '2027-01-03 15:00:00', 8, 300.00, 'OPEN', NULL, NULL);

-- Registrations for Game 1 (FULL: 6 JOINED + 2 WAITLIST in FIFO order: Diana first, Taalay second)
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 1, 'JOINED', TRUE,  TIMESTAMP '2026-12-20 10:00:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 2, 'JOINED', TRUE,  TIMESTAMP '2026-12-20 10:10:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 3, 'JOINED', FALSE, TIMESTAMP '2026-12-20 10:20:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 4, 'JOINED', TRUE,  TIMESTAMP '2026-12-20 10:30:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 5, 'JOINED', TRUE,  TIMESTAMP '2026-12-20 10:40:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 6, 'JOINED', FALSE, TIMESTAMP '2026-12-20 10:50:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 7, 'WAITLIST', FALSE, TIMESTAMP '2026-12-20 12:00:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (1, 8, 'WAITLIST', FALSE, TIMESTAMP '2026-12-20 12:15:00', 0, NULL);

-- Registrations for Game 2 (OPEN: 4 JOINED, 6 spots left)
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (2, 3, 'JOINED', TRUE,  TIMESTAMP '2026-12-20 13:00:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (2, 7, 'JOINED', FALSE, TIMESTAMP '2026-12-20 13:10:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (2, 9, 'JOINED', TRUE,  TIMESTAMP '2026-12-20 13:20:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (2, 10, 'JOINED', FALSE, TIMESTAMP '2026-12-20 13:30:00', 0, NULL);

-- Registrations for Game 3 (COMPLETED: score 5-3, goals = 2+1+0+2+1+2 = 8, avg rating = 46.5 / 6 = 7.75)
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (3, 1, 'JOINED', TRUE,  TIMESTAMP '2026-12-16 09:00:00', 2, 8.7);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (3, 2, 'JOINED', TRUE,  TIMESTAMP '2026-12-16 09:15:00', 1, 7.4);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (3, 3, 'JOINED', TRUE,  TIMESTAMP '2026-12-16 09:30:00', 0, 7.8);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (3, 4, 'JOINED', TRUE,  TIMESTAMP '2026-12-16 09:45:00', 2, 8.2);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (3, 5, 'JOINED', TRUE,  TIMESTAMP '2026-12-16 10:00:00', 1, 6.9);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (3, 6, 'JOINED', FALSE, TIMESTAMP '2026-12-16 10:15:00', 2, 7.5);

-- Registrations for Game 4 (OPEN: 2 JOINED, 6 spots left)
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (4, 8, 'JOINED', FALSE, TIMESTAMP '2026-12-20 14:00:00', 0, NULL);
INSERT INTO game_registrations (game_id, player_id, reg_status, paid, joined_at, goals_scored, match_rating) VALUES (4, 9, 'JOINED', TRUE,  TIMESTAMP '2026-12-20 14:10:00', 0, NULL);
