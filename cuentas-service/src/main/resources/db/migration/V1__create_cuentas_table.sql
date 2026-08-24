CREATE TABLE cuentas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    numero VARCHAR(255) NOT NULL,
    titular VARCHAR(255) NOT NULL,
    saldo DECIMAL(38, 2),
    PRIMARY KEY (id),
    CONSTRAINT uk_cuentas_numero UNIQUE (numero)
) ENGINE = InnoDB;
