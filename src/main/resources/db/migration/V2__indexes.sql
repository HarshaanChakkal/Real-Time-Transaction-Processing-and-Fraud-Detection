create index idx_transactions_account_time on transactions(account_id, occurred_at desc);
create index idx_transactions_card_time on transactions(card_id, occurred_at desc);
create index idx_transactions_status_time on transactions(status, occurred_at desc);
create index idx_fraud_alerts_status_time on fraud_alerts(status, created_at desc);
create index idx_fraud_decisions_status_time on fraud_decisions(status, created_at desc);
