-- Partial index supports the read-only operations queue without indexing terminal payments.
CREATE INDEX idx_payments_stalled_review ON payments (updated_at, id)
WHERE status IN ('PENDING', 'PROCESSING');
