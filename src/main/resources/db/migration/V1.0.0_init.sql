create table voters
(
    id         bigserial primary key,
    first_name varchar(100) not null,
    last_name  varchar(100) not null,
    email      varchar(255) not null unique,
    status     varchar(20)  not null,
    created_at timestamptz  not null
);

create table elections
(
    id         bigserial primary key,
    name       varchar(255) not null,
    status     varchar(20)  not null,
    created_at timestamptz  not null
);

create table election_options
(
    id          bigserial primary key,
    election_id bigint       not null references elections (id),
    name        varchar(255) not null
);

create table votes
(
    id          bigserial primary key,
    voter_id    bigint      not null references voters (id),
    election_id bigint      not null references elections (id),
    option_id   bigint      not null references election_options (id),
    created_at  timestamptz not null,
    constraint uk_vote_voter_election unique (voter_id, election_id)
);

create index idx_election_options_election_id on election_options (election_id);
create index idx_votes_election_id on votes (election_id);
create index idx_votes_option_id on votes (option_id);