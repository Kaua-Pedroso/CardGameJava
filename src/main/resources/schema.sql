DROP TABLE IF EXISTS carta;

CREATE TABLE carta (
    id INT PRIMARY KEY AUTO_INCREMENT,
    tipo_carta VARCHAR(20) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    codigo VARCHAR(20) NOT NULL,
    raridade VARCHAR(20) NOT NULL,
    nivel INT,
    ataque INT,
    defesa INT,
    atributo VARCHAR(30),
    tipo_magica VARCHAR(30),
    bonus_ataque INT,
    velocidade_spell INT
);