-- Usta profiline "uzmanlık başlığı" (örn. "Elektrik Ustası") ve profil fotoğrafı adresi eklenir.
-- Fotoğraf dosya olarak değil, https adresi olarak tutulur; doğrulama backend'de yapılır.
ALTER TABLE provider_profiles
    ADD COLUMN headline  VARCHAR(80)  NULL AFTER user_id,
    ADD COLUMN photo_url VARCHAR(500) NULL AFTER headline;
