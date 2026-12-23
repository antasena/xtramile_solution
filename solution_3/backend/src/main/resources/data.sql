INSERT INTO state_lookup (code, name)
SELECT
    'NSW',
    'New South Wales'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'NSW'
);
INSERT INTO state_lookup (code, name)
SELECT
    'VIC',
    'Victoria'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'VIC'
);
INSERT INTO state_lookup (code, name)
SELECT
    'QLD',
    'Queensland'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'QLD'
);
INSERT INTO state_lookup (code, name)
SELECT
    'SA',
    'South Australia'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'SA'
);
INSERT INTO state_lookup (code, name)
SELECT
    'WA',
    'Western Australia'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'WA'
);
INSERT INTO state_lookup (code, name)
SELECT
    'TAS',
    'Tasmania'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'TAS'
);
INSERT INTO state_lookup (code, name)
SELECT
    'NT',
    'Northern Territory'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'NT'
);
INSERT INTO state_lookup (code, name)
SELECT
    'ACT',
    'Australian Capital Territory'
WHERE NOT EXISTS (
    SELECT 1
    FROM state_lookup
    WHERE code = 'ACT'
);

INSERT INTO app_user (id, username, password_hash, enabled, role, created_at, updated_at)
SELECT
    UUID '0f8fad5b-d9cb-469f-a165-70867728950e',
    'demo',
    '$2a$10$tnyQBuLjcjWU1FdtBjFDWuNtoOirC8mFoW4XZyyy8FB.BT4o5vrNW',
    TRUE,
    'USER',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM app_user
    WHERE username = 'demo'
);

INSERT INTO app_user (id, username, password_hash, enabled, role, created_at, updated_at)
SELECT
    UUID '0f8fad5b-d9cb-469f-a165-70867728950f',
    'internal',
    '$2a$10$KPRAYUCV8jZUtqLvfpO5ru5u1pzv8FdNHoRbkxRyLOi7ntzfSBFmS',
    TRUE,
    'INTERNAL',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM app_user
    WHERE username = 'internal'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000001',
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
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000001'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000001',
    UUID '00000000-0000-4000-8000-000000000001',
    '1 Example Street',
    'Sydney',
    'NSW',
    '2000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000001'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000002',
    'P000002',
    'Jane',
    'jane',
    'Martin',
    'martin',
    DATE '1962-03-11',
    'OTHER',
    '0412000002',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000002'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000002',
    UUID '00000000-0000-4000-8000-000000000002',
    '12 Harbour Road',
    'Parramatta',
    'NSW',
    '2150',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000002'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000003',
    'P000003',
    'Michael',
    'michael',
    'Hall',
    'hall',
    DATE '1969-04-16',
    'MALE',
    '0412000003',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000003'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000003',
    UUID '00000000-0000-4000-8000-000000000003',
    '13 Eucalyptus Avenue',
    'Melbourne',
    'VIC',
    '3000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000003'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000004',
    'P000004',
    'Sarah',
    'sarah',
    'Harris',
    'harris',
    DATE '1976-05-21',
    'FEMALE',
    '0412000004',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000004'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000004',
    UUID '00000000-0000-4000-8000-000000000004',
    '14 Wattle Crescent',
    'Geelong',
    'VIC',
    '3220',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000004'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000005',
    'P000005',
    'David',
    'david',
    'Allen',
    'allen',
    DATE '1983-06-26',
    'OTHER',
    '0412000005',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000005'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000005',
    UUID '00000000-0000-4000-8000-000000000005',
    '15 Ocean Parade',
    'Brisbane',
    'QLD',
    '4000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000005'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000006',
    'P000006',
    'Emma',
    'emma',
    'Scott',
    'scott',
    DATE '1990-07-03',
    'MALE',
    '0412000006',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000006'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000006',
    UUID '00000000-0000-4000-8000-000000000006',
    '16 Banksia Close',
    'Cairns',
    'QLD',
    '4870',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000006'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000007',
    'P000007',
    'James',
    'james',
    'Adams',
    'adams',
    DATE '1997-08-08',
    'FEMALE',
    '0412000007',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000007'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000007',
    UUID '00000000-0000-4000-8000-000000000007',
    '17 Riverview Drive',
    'Adelaide',
    'SA',
    '5000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000007'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000008',
    'P000008',
    'Olivia',
    'olivia',
    'Doe',
    'doe',
    DATE '2004-09-13',
    'OTHER',
    '0412000008',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000008'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000008',
    UUID '00000000-0000-4000-8000-000000000008',
    '18 Hillside Terrace',
    'Perth',
    'WA',
    '6000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000008'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000009',
    'P000009',
    'Robert',
    'robert',
    'Brown',
    'brown',
    DATE '1951-10-18',
    'MALE',
    '0412000009',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000009'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000009',
    UUID '00000000-0000-4000-8000-000000000009',
    '19 Station Street',
    'Hobart',
    'TAS',
    '7000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000009'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000010',
    'P000010',
    'Sophia',
    'sophia',
    'Nguyen',
    'nguyen',
    DATE '1958-11-23',
    'FEMALE',
    '0412000010',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000010'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000010',
    UUID '00000000-0000-4000-8000-000000000010',
    '20 Park Lane',
    'Darwin',
    'NT',
    '0800',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000010'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000011',
    'P000011',
    'William',
    'william',
    'Walker',
    'walker',
    DATE '1965-12-28',
    'OTHER',
    '0412000011',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000011'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000011',
    UUID '00000000-0000-4000-8000-000000000011',
    '21 Example Street',
    'Canberra',
    'ACT',
    '2600',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000011'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000012',
    'P000012',
    'Ava',
    'ava',
    'White',
    'white',
    DATE '1972-01-05',
    'MALE',
    '0412000012',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000012'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000012',
    UUID '00000000-0000-4000-8000-000000000012',
    '22 Harbour Road',
    'Sydney',
    'NSW',
    '2000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000012'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000013',
    'P000013',
    'Thomas',
    'thomas',
    'Lewis',
    'lewis',
    DATE '1979-02-10',
    'FEMALE',
    '0412000013',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000013'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000013',
    UUID '00000000-0000-4000-8000-000000000013',
    '23 Eucalyptus Avenue',
    'Parramatta',
    'NSW',
    '2150',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000013'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000014',
    'P000014',
    'Isabella',
    'isabella',
    'Wright',
    'wright',
    DATE '1986-03-15',
    'OTHER',
    '0412000014',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000014'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000014',
    UUID '00000000-0000-4000-8000-000000000014',
    '24 Wattle Crescent',
    'Melbourne',
    'VIC',
    '3000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000014'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000015',
    'P000015',
    'Daniel',
    'daniel',
    'Baker',
    'baker',
    DATE '1993-04-20',
    'MALE',
    '0412000015',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000015'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000015',
    UUID '00000000-0000-4000-8000-000000000015',
    '25 Ocean Parade',
    'Geelong',
    'VIC',
    '3220',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000015'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000016',
    'P000016',
    'Mia',
    'mia',
    'Mitchell',
    'mitchell',
    DATE '2000-05-25',
    'FEMALE',
    '0412000016',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000016'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000016',
    UUID '00000000-0000-4000-8000-000000000016',
    '26 Banksia Close',
    'Brisbane',
    'QLD',
    '4000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000016'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000017',
    'P000017',
    'Matthew',
    'matthew',
    'Jones',
    'jones',
    DATE '2007-06-02',
    'OTHER',
    '0412000017',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000017'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000017',
    UUID '00000000-0000-4000-8000-000000000017',
    '27 Riverview Drive',
    'Cairns',
    'QLD',
    '4870',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000017'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000018',
    'P000018',
    'Charlotte',
    'charlotte',
    'Taylor',
    'taylor',
    DATE '1954-07-07',
    'MALE',
    '0412000018',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000018'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000018',
    UUID '00000000-0000-4000-8000-000000000018',
    '28 Hillside Terrace',
    'Adelaide',
    'SA',
    '5000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000018'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000019',
    'P000019',
    'Andrew',
    'andrew',
    'Lee',
    'lee',
    DATE '1961-08-12',
    'FEMALE',
    '0412000019',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000019'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000019',
    UUID '00000000-0000-4000-8000-000000000019',
    '29 Station Street',
    'Perth',
    'WA',
    '6000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000019'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000020',
    'P000020',
    'Amelia',
    'amelia',
    'Young',
    'young',
    DATE '1968-09-17',
    'OTHER',
    '0412000020',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000020'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000020',
    UUID '00000000-0000-4000-8000-000000000020',
    '30 Park Lane',
    'Hobart',
    'TAS',
    '7000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000020'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000021',
    'P000021',
    'Joseph',
    'joseph',
    'Clarke',
    'clarke',
    DATE '1975-10-22',
    'MALE',
    '0412000021',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000021'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000021',
    UUID '00000000-0000-4000-8000-000000000021',
    '31 Example Street',
    'Darwin',
    'NT',
    '0800',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000021'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000022',
    'P000022',
    'Harper',
    'harper',
    'King',
    'king',
    DATE '1982-11-27',
    'FEMALE',
    '0412000022',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000022'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000022',
    UUID '00000000-0000-4000-8000-000000000022',
    '32 Harbour Road',
    'Canberra',
    'ACT',
    '2600',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000022'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000023',
    'P000023',
    'Samuel',
    'samuel',
    'Green',
    'green',
    DATE '1989-12-04',
    'OTHER',
    '0412000023',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000023'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000023',
    UUID '00000000-0000-4000-8000-000000000023',
    '33 Eucalyptus Avenue',
    'Sydney',
    'NSW',
    '2000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000023'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000024',
    'P000024',
    'Evelyn',
    'evelyn',
    'Carter',
    'carter',
    DATE '1996-01-09',
    'MALE',
    '0412000024',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000024'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000024',
    UUID '00000000-0000-4000-8000-000000000024',
    '34 Wattle Crescent',
    'Parramatta',
    'NSW',
    '2150',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000024'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000025',
    'P000025',
    'Alexander',
    'alexander',
    'Smith',
    'smith',
    DATE '2003-02-14',
    'FEMALE',
    '0412000025',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000025'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000025',
    UUID '00000000-0000-4000-8000-000000000025',
    '35 Ocean Parade',
    'Melbourne',
    'VIC',
    '3000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000025'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000026',
    'P000026',
    'John',
    'john',
    'Wilson',
    'wilson',
    DATE '1950-03-19',
    'OTHER',
    '0412000026',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000026'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000026',
    UUID '00000000-0000-4000-8000-000000000026',
    '36 Banksia Close',
    'Geelong',
    'VIC',
    '3220',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000026'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000027',
    'P000027',
    'Jane',
    'jane',
    'Martin',
    'martin',
    DATE '1957-04-24',
    'MALE',
    '0412000027',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000027'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000027',
    UUID '00000000-0000-4000-8000-000000000027',
    '37 Riverview Drive',
    'Brisbane',
    'QLD',
    '4000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000027'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000028',
    'P000028',
    'Michael',
    'michael',
    'Hall',
    'hall',
    DATE '1964-05-01',
    'FEMALE',
    '0412000028',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000028'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000028',
    UUID '00000000-0000-4000-8000-000000000028',
    '38 Hillside Terrace',
    'Cairns',
    'QLD',
    '4870',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000028'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000029',
    'P000029',
    'Sarah',
    'sarah',
    'Harris',
    'harris',
    DATE '1971-06-06',
    'OTHER',
    '0412000029',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000029'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000029',
    UUID '00000000-0000-4000-8000-000000000029',
    '39 Station Street',
    'Adelaide',
    'SA',
    '5000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000029'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000030',
    'P000030',
    'David',
    'david',
    'Allen',
    'allen',
    DATE '1978-07-11',
    'MALE',
    '0412000030',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000030'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000030',
    UUID '00000000-0000-4000-8000-000000000030',
    '40 Park Lane',
    'Perth',
    'WA',
    '6000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000030'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000031',
    'P000031',
    'Emma',
    'emma',
    'Scott',
    'scott',
    DATE '1985-08-16',
    'FEMALE',
    '0412000031',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000031'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000031',
    UUID '00000000-0000-4000-8000-000000000031',
    '41 Example Street',
    'Hobart',
    'TAS',
    '7000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000031'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000032',
    'P000032',
    'James',
    'james',
    'Adams',
    'adams',
    DATE '1992-09-21',
    'OTHER',
    '0412000032',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000032'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000032',
    UUID '00000000-0000-4000-8000-000000000032',
    '42 Harbour Road',
    'Darwin',
    'NT',
    '0800',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000032'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000033',
    'P000033',
    'Olivia',
    'olivia',
    'Doe',
    'doe',
    DATE '1999-10-26',
    'MALE',
    '0412000033',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000033'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000033',
    UUID '00000000-0000-4000-8000-000000000033',
    '43 Eucalyptus Avenue',
    'Canberra',
    'ACT',
    '2600',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000033'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000034',
    'P000034',
    'Robert',
    'robert',
    'Brown',
    'brown',
    DATE '2006-11-03',
    'FEMALE',
    '0412000034',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000034'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000034',
    UUID '00000000-0000-4000-8000-000000000034',
    '44 Wattle Crescent',
    'Sydney',
    'NSW',
    '2000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000034'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000035',
    'P000035',
    'Sophia',
    'sophia',
    'Nguyen',
    'nguyen',
    DATE '1953-12-08',
    'OTHER',
    '0412000035',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000035'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000035',
    UUID '00000000-0000-4000-8000-000000000035',
    '45 Ocean Parade',
    'Parramatta',
    'NSW',
    '2150',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000035'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000036',
    'P000036',
    'William',
    'william',
    'Walker',
    'walker',
    DATE '1960-01-13',
    'MALE',
    '0412000036',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000036'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000036',
    UUID '00000000-0000-4000-8000-000000000036',
    '46 Banksia Close',
    'Melbourne',
    'VIC',
    '3000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000036'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000037',
    'P000037',
    'Alexandrina',
    'alexandrina',
    'Vandenberg-Harrison',
    'vandenberg-harrison',
    DATE '1967-02-18',
    'FEMALE',
    '0412000037',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000037'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000037',
    UUID '00000000-0000-4000-8000-000000000037',
    '47 Riverview Drive',
    'Geelong',
    'VIC',
    '3220',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000037'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000038',
    'P000038',
    'Thomas',
    'thomas',
    'Lewis',
    'lewis',
    DATE '1974-03-23',
    'OTHER',
    '0412000038',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000038'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000038',
    UUID '00000000-0000-4000-8000-000000000038',
    '48 Hillside Terrace',
    'Brisbane',
    'QLD',
    '4000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000038'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000039',
    'P000039',
    'Isabella',
    'isabella',
    'Wright',
    'wright',
    DATE '1981-04-28',
    'MALE',
    '0412000039',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000039'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000039',
    UUID '00000000-0000-4000-8000-000000000039',
    '49 Station Street',
    'Cairns',
    'QLD',
    '4870',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000039'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000040',
    'P000040',
    'Daniel',
    'daniel',
    'Baker',
    'baker',
    DATE '1988-05-05',
    'FEMALE',
    '0412000040',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000040'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000040',
    UUID '00000000-0000-4000-8000-000000000040',
    '50 Park Lane',
    'Adelaide',
    'SA',
    '5000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000040'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000041',
    'P000041',
    'Mia',
    'mia',
    'Mitchell',
    'mitchell',
    DATE '1995-06-10',
    'OTHER',
    '0412000041',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000041'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000041',
    UUID '00000000-0000-4000-8000-000000000041',
    '51 Example Street',
    'Perth',
    'WA',
    '6000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000041'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000042',
    'P000042',
    'Matthew',
    'matthew',
    'Jones',
    'jones',
    DATE '2002-07-15',
    'MALE',
    '0412000042',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000042'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000042',
    UUID '00000000-0000-4000-8000-000000000042',
    '52 Harbour Road',
    'Hobart',
    'TAS',
    '7000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000042'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000043',
    'P000043',
    'Charlotte',
    'charlotte',
    'Taylor',
    'taylor',
    DATE '1949-08-20',
    'FEMALE',
    '0412000043',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000043'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000043',
    UUID '00000000-0000-4000-8000-000000000043',
    '53 Eucalyptus Avenue',
    'Darwin',
    'NT',
    '0800',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000043'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000044',
    'P000044',
    'Andrew',
    'andrew',
    'Lee',
    'lee',
    DATE '1956-09-25',
    'OTHER',
    '0412000044',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000044'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000044',
    UUID '00000000-0000-4000-8000-000000000044',
    '54 Wattle Crescent',
    'Canberra',
    'ACT',
    '2600',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000044'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000045',
    'P000045',
    'Amelia',
    'amelia',
    'Young',
    'young',
    DATE '1963-10-02',
    'MALE',
    '0412000045',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000045'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000045',
    UUID '00000000-0000-4000-8000-000000000045',
    '55 Ocean Parade',
    'Sydney',
    'NSW',
    '2000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000045'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000046',
    'P000046',
    'Joseph',
    'joseph',
    'Clarke',
    'clarke',
    DATE '1970-11-07',
    'FEMALE',
    '0412000046',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000046'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000046',
    UUID '00000000-0000-4000-8000-000000000046',
    '56 Banksia Close',
    'Parramatta',
    'NSW',
    '2150',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000046'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000047',
    'P000047',
    'Harper',
    'harper',
    'King',
    'king',
    DATE '1977-12-12',
    'OTHER',
    '0412000047',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000047'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000047',
    UUID '00000000-0000-4000-8000-000000000047',
    '57 Riverview Drive',
    'Melbourne',
    'VIC',
    '3000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000047'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000048',
    'P000048',
    'Samuel',
    'samuel',
    'Green',
    'green',
    DATE '1984-01-17',
    'MALE',
    '0412000048',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000048'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000048',
    UUID '00000000-0000-4000-8000-000000000048',
    '1250 Very Long Example Boulevard North West Terrace',
    'Geelong',
    'VIC',
    '3220',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000048'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000049',
    'P000049',
    'Evelyn',
    'evelyn',
    'Carter',
    'carter',
    DATE '1991-02-22',
    'FEMALE',
    '0412000049',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000049'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000049',
    UUID '00000000-0000-4000-8000-000000000049',
    '59 Station Street',
    'Brisbane',
    'QLD',
    '4000',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000049'
);

INSERT INTO patient (id, pid, first_name, first_name_key, last_name, last_name_key, date_of_birth, gender, phone_number, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-8000-000000000050',
    'P000050',
    'Alexander',
    'alexander',
    'Smith',
    'smith',
    DATE '1998-03-27',
    'OTHER',
    '0412000050',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient
    WHERE pid = 'P000050'
);

INSERT INTO patient_address (id, patient_id, address_line, suburb, state_code, postcode, version)
SELECT
    UUID '00000000-0000-4000-9000-000000000050',
    UUID '00000000-0000-4000-8000-000000000050',
    '60 Park Lane',
    'Cairns',
    'QLD',
    '4870',
    0
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_address
    WHERE patient_id = UUID '00000000-0000-4000-8000-000000000050'
);

INSERT INTO patient_note (id, patient_id, note_text, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-a000-000000000001',
    UUID '00000000-0000-4000-8000-000000000001',
    'Patient prefers morning contact.',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_note
    WHERE id = UUID '00000000-0000-4000-a000-000000000001'
);

INSERT INTO patient_note (id, patient_id, note_text, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-a000-000000000002',
    UUID '00000000-0000-4000-8000-000000000001',
    'Confirmed address details during registration.',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_note
    WHERE id = UUID '00000000-0000-4000-a000-000000000002'
);

INSERT INTO patient_note (id, patient_id, note_text, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-a000-000000000003',
    UUID '00000000-0000-4000-8000-000000000001',
    'Requested a callback after business hours.',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_note
    WHERE id = UUID '00000000-0000-4000-a000-000000000003'
);

INSERT INTO patient_note (id, patient_id, note_text, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-a000-000000000004',
    UUID '00000000-0000-4000-8000-000000000001',
    'Outdated note retained as deleted seed data.',
    'DELETED',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_note
    WHERE id = UUID '00000000-0000-4000-a000-000000000004'
);

INSERT INTO patient_note (id, patient_id, note_text, record_status, version, created_at, updated_at)
SELECT
    UUID '00000000-0000-4000-a000-000000000005',
    UUID '00000000-0000-4000-8000-000000000002',
    'Patient asked for concise appointment summaries.',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1
    FROM patient_note
    WHERE id = UUID '00000000-0000-4000-a000-000000000005'
);
