CREATE SEQUENCE IF NOT EXISTS patient_pid_seq START WITH 1 INCREMENT BY 1;

MERGE INTO state_lookup (code, name) KEY(code) VALUES ('NSW', 'New South Wales');
MERGE INTO state_lookup (code, name) KEY(code) VALUES ('VIC', 'Victoria');
MERGE INTO state_lookup (code, name) KEY(code) VALUES ('QLD', 'Queensland');
MERGE INTO state_lookup (code, name) KEY(code) VALUES ('SA', 'South Australia');
MERGE INTO state_lookup (code, name) KEY(code) VALUES ('WA', 'Western Australia');
MERGE INTO state_lookup (code, name) KEY(code) VALUES ('TAS', 'Tasmania');
MERGE INTO state_lookup (code, name) KEY(code) VALUES ('NT', 'Northern Territory');
MERGE INTO state_lookup (code, name) KEY(code) VALUES ('ACT', 'Australian Capital Territory');

MERGE INTO app_user (id, username, password_hash, enabled, created_at, updated_at) KEY(username) VALUES (
    UUID '0f8fad5b-d9cb-469f-a165-70867728950e',
    'demo',
    '$2a$10$tnyQBuLjcjWU1FdtBjFDWuNtoOirC8mFoW4XZyyy8FB.BT4o5vrNW',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);
