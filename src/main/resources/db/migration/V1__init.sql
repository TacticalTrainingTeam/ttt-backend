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
    id          uuid primary key,
    name        varchar(100)  not null,
    image       varchar(1000) not null,
    description varchar(1000) not null,
    is_ribbon   boolean       not null default true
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
