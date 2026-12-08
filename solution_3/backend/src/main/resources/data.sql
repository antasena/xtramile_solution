CREATE SEQUENCE IF NOT EXISTS patient_pid_seq START WITH 2 INCREMENT BY 1;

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

MERGE INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at) KEY(pid) VALUES (
    UUID '8f14e45f-ceea-4a96-9a36-5f2a4f3f1001',
    'P000001',
    'John',
    'john',
    'Doe',
    'doe',
    DATE '1980-01-15',
    'MALE',
    '0412345000',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

MERGE INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version) KEY(patient_id) VALUES (
    UUID '8f14e45f-ceea-4a96-9a36-5f2a4f3f2001',
    UUID '8f14e45f-ceea-4a96-9a36-5f2a4f3f1001',
    '1 Example Street',
    'Sydney',
    'NSW',
    '2000',
    0
);
