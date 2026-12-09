create table polls (
    id uuid primary key,
    question varchar(255),
    description varchar(255),
    start_date timestamp,
    end_date timestamp,
    anonymous boolean not null
);

create table poll_options (
    id uuid primary key,
    text varchar(255),
    poll_id uuid not null references polls (id)
);

create table votes (
    id uuid primary key,
    poll_id uuid not null references polls (id),
    option_id uuid not null references poll_options (id),
    resident_id varchar(255) not null,
    voted_at timestamp,
    constraint uk_votes_poll_resident unique (poll_id, resident_id)
);
