CREATE TABLE file_export_jobs (
    id UUID PRIMARY KEY,
    account_id BIGINT NOT NULL REFERENCES accounts(id),
    from_date DATE NOT NULL,
    to_date DATE NOT NULL,
    format VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    content BYTEA,
    content_type VARCHAR(150),
    filename VARCHAR(255),
    error_message VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,
    CONSTRAINT file_export_jobs_format_valid CHECK (format IN ('EXCEL', 'PDF')),
    CONSTRAINT file_export_jobs_status_valid CHECK (
        status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED')
    ),
    CONSTRAINT file_export_jobs_date_range_valid CHECK (from_date <= to_date)
);

CREATE INDEX idx_file_export_jobs_account_id ON file_export_jobs(account_id);
CREATE INDEX idx_file_export_jobs_status ON file_export_jobs(status);
