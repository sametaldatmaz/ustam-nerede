-- =====================================================================
-- Ustam Nerede? - İlk şema
-- Not: Teklif / fiyat teklifi sistemi YOKTUR. Müşteri ustayı doğrudan
-- seçer ve randevu oluşturur; bu yüzden hiçbir tabloda fiyat alanı yok.
-- =====================================================================

CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    -- E-posta Türkçe kelime değildir: turkish_ci'de 'I' <> 'i' olduğundan
    -- ALI@x.com ve ali@x.com iki ayrı kayıt olabilirdi. Bu yüzden genel collation.
    email         VARCHAR(120) NOT NULL COLLATE utf8mb4_0900_ai_ci,
    phone         VARCHAR(20)  NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    enabled       BIT(1)       NOT NULL DEFAULT 1,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_phone UNIQUE (phone),
    CONSTRAINT ck_users_role CHECK (role IN ('CUSTOMER', 'PROVIDER', 'ADMIN'))
) ENGINE = InnoDB;

CREATE TABLE categories (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(60)  NOT NULL,
    description VARCHAR(255) NULL,
    icon_url    VARCHAR(255) NULL,
    -- Silme işlemi soft delete'tir; geçmiş randevular kategoriye bağlı kalır.
    active      BIT(1)       NOT NULL DEFAULT 1,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT uk_categories_name UNIQUE (name)
) ENGINE = InnoDB;

CREATE TABLE provider_profiles (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    user_id          BIGINT        NOT NULL,
    bio              VARCHAR(2000) NULL,
    experience_years INT           NULL,
    city             VARCHAR(60)   NOT NULL,
    district         VARCHAR(60)   NULL,
    -- Admin onaylayana kadar usta herkese açık listede görünmez.
    approved         BIT(1)        NOT NULL DEFAULT 0,
    available        BIT(1)        NOT NULL DEFAULT 1,
    average_rating   DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
    review_count     INT           NOT NULL DEFAULT 0,
    created_at       DATETIME(6)   NOT NULL,
    updated_at       DATETIME(6)   NOT NULL,
    CONSTRAINT pk_provider_profiles PRIMARY KEY (id),
    CONSTRAINT uk_provider_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_provider_profiles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_provider_profiles_experience CHECK (experience_years IS NULL OR experience_years BETWEEN 0 AND 80),
    CONSTRAINT ck_provider_profiles_rating CHECK (average_rating BETWEEN 0 AND 5),
    CONSTRAINT ck_provider_profiles_review_count CHECK (review_count >= 0)
) ENGINE = InnoDB;

CREATE INDEX ix_provider_profiles_city_approved ON provider_profiles (city, approved);

CREATE TABLE provider_categories (
    provider_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    CONSTRAINT pk_provider_categories PRIMARY KEY (provider_id, category_id),
    CONSTRAINT fk_provider_categories_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_provider_categories_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE INDEX ix_provider_categories_category ON provider_categories (category_id);

CREATE TABLE addresses (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NOT NULL,
    title        VARCHAR(40)  NOT NULL,
    city         VARCHAR(60)  NOT NULL,
    district     VARCHAR(60)  NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    is_default   BIT(1)       NOT NULL DEFAULT 0,
    -- Adres silinmez, pasifleştirilir; randevu geçmişi bozulmaz.
    active       BIT(1)       NOT NULL DEFAULT 1,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    CONSTRAINT pk_addresses PRIMARY KEY (id),
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB;

CREATE INDEX ix_addresses_user_active ON addresses (user_id, active);

CREATE TABLE bookings (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    customer_id      BIGINT        NOT NULL,
    provider_id      BIGINT        NOT NULL,
    category_id      BIGINT        NOT NULL,
    address_id       BIGINT        NOT NULL,
    -- Adres anlık görüntüsü: müşteri adresini sonradan düzenlese bile
    -- randevu, oluşturulduğu andaki adresi korur.
    address_city     VARCHAR(60)   NOT NULL,
    address_district VARCHAR(60)   NOT NULL,
    address_line     VARCHAR(255)  NOT NULL,
    scheduled_at     DATETIME(6)   NOT NULL,
    description      VARCHAR(1000) NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    cancel_reason    VARCHAR(255)  NULL,
    cancelled_at     DATETIME(6)   NULL,
    completed_at     DATETIME(6)   NULL,
    -- Optimistic locking: müşteri iptali ile usta onayı aynı anda gelirse
    -- ikinci işlem reddedilir.
    version          BIGINT        NOT NULL DEFAULT 0,
    created_at       DATETIME(6)   NOT NULL,
    updated_at       DATETIME(6)   NOT NULL,
    CONSTRAINT pk_bookings PRIMARY KEY (id),
    CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES users (id),
    CONSTRAINT fk_bookings_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles (id),
    CONSTRAINT fk_bookings_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_bookings_address FOREIGN KEY (address_id) REFERENCES addresses (id),
    CONSTRAINT ck_bookings_status CHECK (status IN ('PENDING', 'CONFIRMED', 'REJECTED', 'COMPLETED', 'CANCELLED'))
) ENGINE = InnoDB;

CREATE INDEX ix_bookings_provider_status ON bookings (provider_id, status);
CREATE INDEX ix_bookings_provider_scheduled ON bookings (provider_id, scheduled_at);
CREATE INDEX ix_bookings_customer ON bookings (customer_id, created_at);

CREATE TABLE reviews (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    booking_id  BIGINT        NOT NULL,
    customer_id BIGINT        NOT NULL,
    provider_id BIGINT        NOT NULL,
    rating      INT           NOT NULL,
    comment     VARCHAR(1000) NULL,
    created_at  DATETIME(6)   NOT NULL,
    updated_at  DATETIME(6)   NOT NULL,
    CONSTRAINT pk_reviews PRIMARY KEY (id),
    -- Her randevu için en fazla bir değerlendirme.
    CONSTRAINT uk_reviews_booking UNIQUE (booking_id),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_reviews_customer FOREIGN KEY (customer_id) REFERENCES users (id),
    CONSTRAINT fk_reviews_provider FOREIGN KEY (provider_id) REFERENCES provider_profiles (id),
    CONSTRAINT ck_reviews_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE = InnoDB;

CREATE INDEX ix_reviews_provider_created ON reviews (provider_id, created_at);
