-- V10__create_group_user_attributes.sql
-- Cria a carta por grupo (tb_group_user_attributes), adiciona validações de intervalo (0..100)
-- nas duas tabelas de cartas e popula as cartas de grupo existentes copiando da carta geral.

ALTER TABLE tb_user_attributes
    ADD CONSTRAINT ck_user_attributes_overall CHECK (overall BETWEEN 0 AND 100),
    ADD CONSTRAINT ck_user_attributes_pace CHECK (pace BETWEEN 0 AND 100),
    ADD CONSTRAINT ck_user_attributes_shooting CHECK (shooting BETWEEN 0 AND 100),
    ADD CONSTRAINT ck_user_attributes_passing CHECK (passing BETWEEN 0 AND 100),
    ADD CONSTRAINT ck_user_attributes_dribbling CHECK (dribbling BETWEEN 0 AND 100),
    ADD CONSTRAINT ck_user_attributes_defending CHECK (defending BETWEEN 0 AND 100),
    ADD CONSTRAINT ck_user_attributes_physicality CHECK (physicality BETWEEN 0 AND 100);

CREATE TABLE tb_group_user_attributes
(
    group_user_attribute_id UUID     PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id                UUID     NOT NULL REFERENCES tb_group (group_id) ON DELETE CASCADE,
    user_id                 UUID     NOT NULL REFERENCES tb_user (user_id) ON DELETE CASCADE,
    overall                 SMALLINT NOT NULL DEFAULT 50,
    pace                    SMALLINT NOT NULL DEFAULT 50,
    shooting                SMALLINT NOT NULL DEFAULT 50,
    passing                 SMALLINT NOT NULL DEFAULT 50,
    dribbling               SMALLINT NOT NULL DEFAULT 50,
    defending               SMALLINT NOT NULL DEFAULT 50,
    physicality             SMALLINT NOT NULL DEFAULT 50,
    calibrated              BOOLEAN  NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_group_user_attributes_group_user UNIQUE (group_id, user_id),
    CONSTRAINT ck_group_user_attributes_overall CHECK (overall BETWEEN 0 AND 100),
    CONSTRAINT ck_group_user_attributes_pace CHECK (pace BETWEEN 0 AND 100),
    CONSTRAINT ck_group_user_attributes_shooting CHECK (shooting BETWEEN 0 AND 100),
    CONSTRAINT ck_group_user_attributes_passing CHECK (passing BETWEEN 0 AND 100),
    CONSTRAINT ck_group_user_attributes_dribbling CHECK (dribbling BETWEEN 0 AND 100),
    CONSTRAINT ck_group_user_attributes_defending CHECK (defending BETWEEN 0 AND 100),
    CONSTRAINT ck_group_user_attributes_physicality CHECK (physicality BETWEEN 0 AND 100)
);

CREATE INDEX idx_group_user_attributes_user_id ON tb_group_user_attributes (user_id);

INSERT INTO tb_group_user_attributes (group_id, user_id, overall, pace, shooting, passing, dribbling, defending, physicality, calibrated)
SELECT pairs.group_id,
       pairs.user_id,
       ua.overall,
       ua.pace,
       ua.shooting,
       ua.passing,
       ua.dribbling,
       ua.defending,
       ua.physicality,
       TRUE
FROM (
    SELECT gm.group_id, gm.user_id FROM tb_group_member gm
    UNION
    SELECT m.group_id, a.user_id FROM tb_attendance a JOIN tb_match m ON m.match_id = a.match_id
    UNION
    SELECT m.group_id, tp.user_id FROM tb_team_player tp JOIN tb_team t ON t.team_id = tp.team_id JOIN tb_match m ON m.match_id = t.match_id
) pairs
JOIN tb_user_attributes ua ON ua.user_id = pairs.user_id;
