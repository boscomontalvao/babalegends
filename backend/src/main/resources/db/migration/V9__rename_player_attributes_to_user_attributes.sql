-- V9__rename_player_attributes_to_user_attributes.sql
-- Renomeia tb_player_attributes para tb_user_attributes para deixar explícito
-- que esta tabela representa a carta geral (perfil) do usuário.

ALTER TABLE tb_player_attributes RENAME TO tb_user_attributes;

ALTER TABLE tb_user_attributes RENAME COLUMN player_attribute_id TO user_attribute_id;

ALTER TABLE tb_user_attributes RENAME CONSTRAINT player_attributes_pkey TO tb_user_attributes_pkey;
ALTER TABLE tb_user_attributes RENAME CONSTRAINT player_attributes_user_id_key TO uq_user_attributes_user;
ALTER TABLE tb_user_attributes RENAME CONSTRAINT player_attributes_user_id_fkey TO fk_user_attributes_user;
