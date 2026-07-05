-- Required by Spring Modulith JPA for transactional event publication
CREATE TABLE IF NOT EXISTS event_publication (
    id               UUID PRIMARY KEY,
    listener_id      TEXT         NOT NULL,
    event_type       TEXT         NOT NULL,
    serialized_event TEXT         NOT NULL,
    publication_date TIMESTAMPTZ  NOT NULL,
    completion_date  TIMESTAMPTZ
);

CREATE INDEX idx_event_pub_incomplete
    ON event_publication (publication_date) WHERE completion_date IS NULL;
