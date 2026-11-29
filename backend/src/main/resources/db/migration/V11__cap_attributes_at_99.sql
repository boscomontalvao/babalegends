-- V11__cap_attributes_at_99.sql
-- Limita a escala de atributos e overall de 0..100 para 0..99 nas duas tabelas de cartas.

UPDATE tb_user_attributes
SET pace        = LEAST(pace, 99),
    shooting    = LEAST(shooting, 99),
    passing     = LEAST(passing, 99),
    dribbling   = LEAST(dribbling, 99),
    defending   = LEAST(defending, 99),
    physicality = LEAST(physicality, 99),
    overall     = ROUND((LEAST(pace, 99) + LEAST(shooting, 99) + LEAST(passing, 99)
        + LEAST(dribbling, 99) + LEAST(defending, 99) + LEAST(physicality, 99)) / 6.0)
WHERE overall > 99
   OR pace > 99
   OR shooting > 99
   OR passing > 99
   OR dribbling > 99
   OR defending > 99
   OR physicality > 99;

UPDATE tb_group_user_attributes
SET pace        = LEAST(pace, 99),
    shooting    = LEAST(shooting, 99),
    passing     = LEAST(passing, 99),
    dribbling   = LEAST(dribbling, 99),
    defending   = LEAST(defending, 99),
    physicality = LEAST(physicality, 99),
    overall     = ROUND((LEAST(pace, 99) + LEAST(shooting, 99) + LEAST(passing, 99)
        + LEAST(dribbling, 99) + LEAST(defending, 99) + LEAST(physicality, 99)) / 6.0)
WHERE overall > 99
   OR pace > 99
   OR shooting > 99
   OR passing > 99
   OR dribbling > 99
   OR defending > 99
   OR physicality > 99;

ALTER TABLE tb_user_attributes
    DROP CONSTRAINT ck_user_attributes_overall,
    DROP CONSTRAINT ck_user_attributes_pace,
    DROP CONSTRAINT ck_user_attributes_shooting,
    DROP CONSTRAINT ck_user_attributes_passing,
    DROP CONSTRAINT ck_user_attributes_dribbling,
    DROP CONSTRAINT ck_user_attributes_defending,
    DROP CONSTRAINT ck_user_attributes_physicality;

ALTER TABLE tb_user_attributes
    ADD CONSTRAINT ck_user_attributes_overall CHECK (overall BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_user_attributes_pace CHECK (pace BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_user_attributes_shooting CHECK (shooting BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_user_attributes_passing CHECK (passing BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_user_attributes_dribbling CHECK (dribbling BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_user_attributes_defending CHECK (defending BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_user_attributes_physicality CHECK (physicality BETWEEN 0 AND 99);

ALTER TABLE tb_group_user_attributes
    DROP CONSTRAINT ck_group_user_attributes_overall,
    DROP CONSTRAINT ck_group_user_attributes_pace,
    DROP CONSTRAINT ck_group_user_attributes_shooting,
    DROP CONSTRAINT ck_group_user_attributes_passing,
    DROP CONSTRAINT ck_group_user_attributes_dribbling,
    DROP CONSTRAINT ck_group_user_attributes_defending,
    DROP CONSTRAINT ck_group_user_attributes_physicality;

ALTER TABLE tb_group_user_attributes
    ADD CONSTRAINT ck_group_user_attributes_overall CHECK (overall BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_group_user_attributes_pace CHECK (pace BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_group_user_attributes_shooting CHECK (shooting BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_group_user_attributes_passing CHECK (passing BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_group_user_attributes_dribbling CHECK (dribbling BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_group_user_attributes_defending CHECK (defending BETWEEN 0 AND 99),
    ADD CONSTRAINT ck_group_user_attributes_physicality CHECK (physicality BETWEEN 0 AND 99);
