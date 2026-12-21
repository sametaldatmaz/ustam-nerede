-- iyzico ile ödeme: randevuda kapora, iş bitince usta ücreti, müşteri onayı / itiraz / otomatik tahsilat.
-- Kart numarası hiçbir tabloda tutulmaz; kart iyzico'da saklanır, burada yalnızca iyzico'nun verdiği anahtarlar durur.

-- iyzico'nun müşteriye verdiği kart saklama anahtarı (müşterinin kayıtlı kartları bu anahtar altında toplanır).
ALTER TABLE users
    ADD COLUMN iyzico_card_user_key VARCHAR(100) NULL;

ALTER TABLE bookings
    -- NOT_REQUIRED: ödeme altyapısı kapalıyken oluşturulan randevu.
    ADD COLUMN payment_status     VARCHAR(30)   NOT NULL DEFAULT 'NOT_REQUIRED',
    ADD COLUMN deposit_amount     DECIMAL(10, 2) NULL,
    -- Usta iş bitince girdiği kalemlerin toplamı (kapora dahil).
    ADD COLUMN total_amount       DECIMAL(10, 2) NULL,
    -- Kaporanın ödendiği kart (iyzico kart jetonu); kalan tutar bu karttan çekilir.
    ADD COLUMN card_token         VARCHAR(100)  NULL,
    ADD COLUMN price_submitted_at DATETIME(6)   NULL,
    -- Müşteri bu zamana kadar onaylamaz veya itiraz etmezse kalan tutar otomatik çekilir.
    ADD COLUMN charge_due_at      DATETIME(6)   NULL,
    ADD COLUMN paid_at            DATETIME(6)   NULL,
    ADD COLUMN payment_note       VARCHAR(500)  NULL,
    ADD CONSTRAINT ck_bookings_payment_status CHECK (payment_status IN
        ('NOT_REQUIRED', 'DEPOSIT_PENDING', 'DEPOSIT_PAID', 'AWAITING_APPROVAL', 'DISPUTED',
         'PAID', 'CHARGE_FAILED', 'REFUNDED'));

CREATE INDEX ix_bookings_payment_due ON bookings (payment_status, charge_due_at);

-- Ustanın iş bitiminde girdiği ücret kalemleri (işçilik, malzeme...).
CREATE TABLE booking_price_items (
    id          BIGINT         NOT NULL AUTO_INCREMENT,
    booking_id  BIGINT         NOT NULL,
    position    INT            NOT NULL,
    description VARCHAR(150)   NOT NULL,
    amount      DECIMAL(10, 2) NOT NULL,
    created_at  DATETIME(6)    NOT NULL,
    updated_at  DATETIME(6)    NOT NULL,
    CONSTRAINT pk_booking_price_items PRIMARY KEY (id),
    CONSTRAINT fk_price_items_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT ck_price_items_amount CHECK (amount > 0)
) ENGINE = InnoDB;

-- iyzico'ya yapılan her ödeme denemesi (kapora, kalan tutar; form veya kayıtlı kart).
CREATE TABLE payments (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    booking_id        BIGINT         NOT NULL,
    type              VARCHAR(20)    NOT NULL,
    method            VARCHAR(20)    NOT NULL,
    status            VARCHAR(20)    NOT NULL,
    amount            DECIMAL(10, 2) NOT NULL,
    -- iyzico isteklerinde conversationId olarak gönderilir; geri dönüş adresinde de kullanılır.
    conversation_id   VARCHAR(64)    NOT NULL,
    checkout_token    VARCHAR(200)   NULL,
    iyzico_payment_id VARCHAR(64)    NULL,
    client_ip         VARCHAR(45)    NULL,
    error_message     VARCHAR(500)   NULL,
    completed_at      DATETIME(6)    NULL,
    created_at        DATETIME(6)    NOT NULL,
    updated_at        DATETIME(6)    NOT NULL,
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT uk_payments_conversation UNIQUE (conversation_id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT ck_payments_type CHECK (type IN ('DEPOSIT', 'REMAINING')),
    CONSTRAINT ck_payments_method CHECK (method IN ('CHECKOUT_FORM', 'SAVED_CARD')),
    CONSTRAINT ck_payments_status CHECK (status IN ('INITIATED', 'SUCCESS', 'FAILED', 'REFUNDED'))
) ENGINE = InnoDB;

CREATE INDEX ix_payments_booking ON payments (booking_id);
