create table transactions (
    transaction_id uuid primary key,
    account_id uuid not null,
    card_id uuid not null,
    merchant_id uuid not null,
    merchant_category varchar(80) not null,
    amount numeric(19, 4) not null,
    occurred_at timestamptz not null,
    latitude numeric(9, 6),
    longitude numeric(9, 6),
    country varchar(2) not null,
    transaction_type varchar(40) not null,
    transaction_channel varchar(40) not null,
    status varchar(40) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table fraud_decisions (
    decision_id uuid primary key,
    transaction_id uuid not null unique references transactions(transaction_id),
    status varchar(40) not null,
    risk_score integer not null,
    explanation text not null,
    created_at timestamptz not null
);

create table triggered_rules (
    id bigserial primary key,
    decision_id uuid not null references fraud_decisions(decision_id) on delete cascade,
    rule_name varchar(120) not null,
    score integer not null,
    description text not null
);

create table fraud_alerts (
    alert_id uuid primary key,
    transaction_id uuid not null unique references transactions(transaction_id),
    account_id uuid not null,
    card_id uuid not null,
    severity varchar(40) not null,
    status varchar(40) not null,
    reason text not null,
    created_at timestamptz not null,
    resolved_at timestamptz
);

create table processed_messages (
    message_id uuid primary key,
    transaction_id uuid not null unique,
    topic varchar(120) not null,
    consumer_group varchar(120) not null,
    processed_at timestamptz not null
);
