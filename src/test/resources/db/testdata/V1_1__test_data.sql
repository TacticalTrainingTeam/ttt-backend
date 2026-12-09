insert into medals (id, name, image, description, is_ribbon) values
    ('6f1c1d1e-0000-4000-8000-000000000001', 'Ehrenmedaille', '/img/ribbons/ttt-medal-of-honor.svg', 'Für außergewöhnliche Verdienste um die Community', false),
    ('6f1c1d1e-0000-4000-8000-000000000004', 'Trainingsband Gold', '/img/ribbons/ttt-ribbon-training-gold.svg', 'Für herausragende Leistungen in der Ausbildung', true);

insert into campaign_ribbons (id, name, campaign, quarter, campaign_year, image) values
    ('6f1c1d1e-0000-4000-8000-000000000002', 'Paradiso Kampagne', 'Paradiso', 'Q4', 2013, '/img/ribbons/ttt_veteran-kampagne-paradiso.png');

insert into abteilungen (id, name, icon, description, authentik_group_id) values
    ('6f1c1d1e-0000-4000-8000-000000000003', 'Missionsbau', '/img/departments/ttt-abt-missionsbau-plakette.svg', 'Erstellt Missionen und Kampagnen', 'aaaaaaaa-0000-4000-8000-000000000001');

insert into members (id, authentik_id, name, member_rank, avatar, member_since, active, last_synced_at) values
    ('6f1c1d1e-0000-4000-8000-000000000010', 'local-1', 'Alpha', 'OFFIZIER', null, '2014-03-01', true, '2026-01-01T12:00:00Z'),
    ('6f1c1d1e-0000-4000-8000-000000000011', 'local-2', 'Bravo', 'SOLDAT', null, '2020-07-15', true, '2026-01-01T12:00:00Z'),
    ('6f1c1d1e-0000-4000-8000-000000000012', 'local-3', 'Charlie', 'UNTEROFFIZIER', null, '2018-11-20', true, '2026-01-01T12:00:00Z'),
    ('6f1c1d1e-0000-4000-8000-000000000013', 'local-4', 'Delta', 'SOLDAT', null, '2019-01-01', false, '2025-06-01T12:00:00Z');

insert into member_medals (member_id, medal_id) values
    ('6f1c1d1e-0000-4000-8000-000000000010', '6f1c1d1e-0000-4000-8000-000000000001'),
    ('6f1c1d1e-0000-4000-8000-000000000010', '6f1c1d1e-0000-4000-8000-000000000004');

insert into member_campaign_ribbons (member_id, campaign_ribbon_id) values
    ('6f1c1d1e-0000-4000-8000-000000000010', '6f1c1d1e-0000-4000-8000-000000000002');

insert into member_abteilungen (member_id, abteilung_id) values
    ('6f1c1d1e-0000-4000-8000-000000000012', '6f1c1d1e-0000-4000-8000-000000000003');
