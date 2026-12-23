CREATE TABLE provider_applications (
    provider_id      BIGINT       NOT NULL,
    business_name    VARCHAR(120) NOT NULL,
    business_address VARCHAR(255) NOT NULL,
    tax_number       VARCHAR(10)  NULL,
    review_note      VARCHAR(500) NULL,
    submitted_at     DATETIME(6)  NOT NULL,
    CONSTRAINT pk_provider_applications PRIMARY KEY (provider_id),
    CONSTRAINT fk_provider_applications_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE provider_documents (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    provider_id  BIGINT      NOT NULL,
    type         VARCHAR(30) NOT NULL,
    content_type VARCHAR(30) NOT NULL,
    data         MEDIUMBLOB  NOT NULL,
    uploaded_at  DATETIME(6) NOT NULL,
    CONSTRAINT pk_provider_documents PRIMARY KEY (id),
    CONSTRAINT uk_provider_documents_type UNIQUE (provider_id, type),
    CONSTRAINT fk_provider_documents_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles (id) ON DELETE CASCADE
) ENGINE = InnoDB;
