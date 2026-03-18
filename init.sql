INSERT INTO orng_auth.users (username)
VALUES ('admin1'),
       ('admin2'),
       ('user01'),
       ('user02'),
       ('region1'),
       ('region2'),
       ('system')
ON CONFLICT (username) DO NOTHING;

INSERT INTO orng_auth.roles (code)
VALUES ('ROLE_MANAGER'),
       ('ROLE_OFFICE_HEAD'),
       ('ROLE_REGION_MANAGER')
ON CONFLICT (code) DO NOTHING;

INSERT INTO orng_auth.user_role (user_id, role_id)
SELECT u.id, r.id
FROM orng_auth.users u
         JOIN orng_auth.roles r ON r.code = 'ROLE_OFFICE_HEAD'
WHERE u.username IN ('admin1', 'admin2', 'system')
ON CONFLICT DO NOTHING;

INSERT INTO orng_auth.user_role (user_id, role_id)
SELECT u.id, r.id
FROM orng_auth.users u
         JOIN orng_auth.roles r ON r.code = 'ROLE_MANAGER'
WHERE u.username IN ('user01', 'user02', 'system')
ON CONFLICT DO NOTHING;

INSERT INTO orng_auth.user_role (user_id, role_id)
SELECT u.id, r.id
FROM orng_auth.users u
         JOIN orng_auth.roles r ON r.code = 'ROLE_REGION_MANAGER'
WHERE u.username IN ('region1', 'region2', 'system')
ON CONFLICT DO NOTHING;

INSERT INTO orng_auth.credentials (user_id, hash, salt)
SELECT u.id,
       '$2a$10$bLizDEiVzJ3UdZz38/cpkummoMBwOsenB.oM6pOeatk4FjFCne07.',
       '$2a$10$bLizDEiVzJ3UdZz38/cpku'
FROM orng_auth.users u
ON CONFLICT DO NOTHING;
