create table members (
    id             uuid primary key,
    authentik_id   varchar(64)  not null unique,
    name           varchar(100) not null,
    member_rank    varchar(20)  not null,
    avatar         varchar(1000),
    member_since   date,
    active         boolean      not null,
    last_synced_at timestamp with time zone
);

create table medals (
    id                 uuid primary key,
    name               varchar(100)  not null,
    image              varchar(1000) not null,
    description        varchar(1000) not null,
    is_ribbon          boolean       not null default true,
    authentik_group_id uuid unique
);

create table campaign_ribbons (
    id            uuid primary key,
    name          varchar(100)  not null,
    campaign      varchar(100)  not null,
    quarter       varchar(2) check (quarter in ('Q1', 'Q2', 'Q3', 'Q4')),
    campaign_year integer       not null,
    image         varchar(1000) not null
);

create table abteilungen (
    id                 uuid primary key,
    name               varchar(100)  not null,
    icon               varchar(1000) not null,
    description        varchar(1000) not null,
    authentik_group_id uuid          not null unique
);

create table funktionen (
    id                 uuid primary key,
    name               varchar(100) not null,
    authentik_group_id uuid         not null unique
);

create table member_medals (
    member_id uuid not null references members (id) on delete cascade,
    medal_id  uuid not null references medals (id),
    primary key (member_id, medal_id)
);

create table member_campaign_ribbons (
    member_id          uuid not null references members (id) on delete cascade,
    campaign_ribbon_id uuid not null references campaign_ribbons (id),
    primary key (member_id, campaign_ribbon_id)
);

create table member_abteilungen (
    member_id    uuid not null references members (id) on delete cascade,
    abteilung_id uuid not null references abteilungen (id),
    primary key (member_id, abteilung_id)
);

create index idx_members_active on members (active);

insert into abteilungen (id, name, icon, description, authentik_group_id) values
    ('7b140b8d-73eb-4dc9-a1f8-69463df7d0d8', 'E-Sports', '/img/departments/ttt-abt-esports-plakette.svg', 'Wettkampforientiertes Spielen und Teilnahme an Turnieren', '7b140b8d-73eb-4dc9-a1f8-69463df7d0d8'),
    ('97ea9ac3-c32e-4edc-90e8-b4b71577a1cb', 'Eventmanagement', '/img/departments/ttt-abt-eventmanagement-plakette.svg', 'Planung und Organisation von Events', '97ea9ac3-c32e-4edc-90e8-b4b71577a1cb'),
    ('76683bcf-bf7a-4d2f-8cc0-aabc14f2b677', 'Finanzen & Verwaltung', '/img/departments/ttt-abt-finanzen-verwaltung-plakette.svg', 'Administrative Verwaltung der Community', '76683bcf-bf7a-4d2f-8cc0-aabc14f2b677'),
    ('6ae3ba46-cfd5-4d51-80f0-c4d762fe0688', 'Missionsbau', '/img/departments/ttt-abt-missionsbau-plakette.svg', 'Wissensvermittlung & Multiplikation im Missionsbau', '6ae3ba46-cfd5-4d51-80f0-c4d762fe0688'),
    ('62c4d769-14d5-45f2-969b-ea9aef4f7982', 'Personal', '/img/departments/ttt-abt-personal-plakette.svg', 'Rekrutierung und Betreuung neuer Mitglieder', '62c4d769-14d5-45f2-969b-ea9aef4f7982'),
    ('e94af36a-b227-47a1-a58f-3a5bd108400e', 'PR', '/img/departments/ttt-abt-pr-plakette.svg', 'Social Media und Öffentlichkeitsarbeit', 'e94af36a-b227-47a1-a58f-3a5bd108400e'),
    ('2cf9b205-ca05-4c46-bc98-fbd61535d676', 'Qualitätsmanagement', '/img/departments/ttt-abt-qualitaetsmanagement-plakette.svg', 'Qualitätssicherung der Missionen', '2cf9b205-ca05-4c46-bc98-fbd61535d676'),
    ('017f5abb-d5d2-4fc3-9412-35d832069bf0', 'Technik', '/img/departments/ttt-abt-technik-plakette.svg', 'Technische Verwaltung der Community', '017f5abb-d5d2-4fc3-9412-35d832069bf0'),
    ('3e65b166-885f-4358-aaa1-e9b4205fcd8f', 'Trainings', '/img/departments/ttt-abt-trainings-plakette.svg', 'Verwaltung und Durchführung von Trainings', '3e65b166-885f-4358-aaa1-e9b4205fcd8f'),
    ('41ef10b1-b343-4ebd-9a1a-a8e37ece688c', 'Verbindung Extern', '/img/departments/ttt-abt-verbindung-extern-plakette.svg', 'Kontaktpflege zu externen Communities und Partnern', '41ef10b1-b343-4ebd-9a1a-a8e37ece688c'),
    ('5c516915-8835-47c7-8cc3-73c97117277c', 'Verbindung Intern', '/img/departments/ttt-abt-verbindung-intern-plakette.svg', 'Community-Management', '5c516915-8835-47c7-8cc3-73c97117277c');

insert into funktionen (id, name, authentik_group_id) values
    ('1c3fb5f9-965f-44b6-895d-cf4216fbca1a', 'Trainer', '1c3fb5f9-965f-44b6-895d-cf4216fbca1a'),
    ('6b616b49-fbe6-4afd-a18d-c30de19178bf', 'Missionsbauer', '6b616b49-fbe6-4afd-a18d-c30de19178bf');

insert into medals (id, name, image, description, is_ribbon, authentik_group_id) values
    ('ac29af9a-7d78-4040-aa37-a59f9b97d397', 'Medal of Honor', '/img/ribbons/ttt-medal-of-honor.svg', '', false, 'ac29af9a-7d78-4040-aa37-a59f9b97d397');
