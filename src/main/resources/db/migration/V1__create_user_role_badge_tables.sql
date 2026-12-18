CREATE TABLE roles
(
    id              UUID    NOT NULL PRIMARY KEY,
    code            VARCHAR NOT NULL UNIQUE,
    type            VARCHAR NOT NULL,
    name            VARCHAR NOT NULL,
    description     VARCHAR,
    image_reference VARCHAR
);

CREATE TABLE badges
(
    id              UUID    NOT NULL PRIMARY KEY,
    type            VARCHAR NOT NULL,
    name            VARCHAR NOT NULL,
    weight          INTEGER NOT NULL,
    description     VARCHAR,
    image_reference VARCHAR
);

CREATE TABLE users
(
    id           UUID    NOT NULL PRIMARY KEY,
    name         VARCHAR NOT NULL,
    avatar_url   VARCHAR,
    steam_id     VARCHAR,
    arma3_name   VARCHAR,
    member_since DATE
);

CREATE TABLE user_roles
(
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE user_badges
(
    user_id  UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    badge_id UUID NOT NULL REFERENCES badges (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, badge_id)
);