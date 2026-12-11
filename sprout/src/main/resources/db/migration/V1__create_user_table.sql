CREATE SEQUENCE IF NOT EXISTS _user_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS _user
(
    id        BIGINT       NOT NULL,
    firstname VARCHAR(255),
    lastname  VARCHAR(255),
    email     VARCHAR(255) NOT NULL,
    password  VARCHAR(255) NOT NULL,
    role      VARCHAR(255) NOT NULL,

    CONSTRAINT pk_user PRIMARY KEY (id),
    CONSTRAINT emailUnique UNIQUE (email),
    CONSTRAINT chk_user_role CHECK (role IN ('USER', 'ADMIN'))
);

ALTER SEQUENCE _user_seq OWNED BY _user.id;