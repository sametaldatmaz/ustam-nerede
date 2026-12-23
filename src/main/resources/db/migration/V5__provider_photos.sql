CREATE TABLE provider_photos (
    provider_id BIGINT     NOT NULL,
    data        MEDIUMBLOB NOT NULL,
    CONSTRAINT pk_provider_photos PRIMARY KEY (provider_id),
    CONSTRAINT fk_provider_photos_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles (id) ON DELETE CASCADE
) ENGINE = InnoDB;
