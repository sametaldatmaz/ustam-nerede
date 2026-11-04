-- Başlangıç kategorileri. Flyway her migration'ı yalnızca bir kez çalıştırır;
-- bu yüzden kategoriler uygulama her açıldığında tekrar eklenmez.
-- INSERT IGNORE: aynı isimde kategori zaten varsa (uk_categories_name) hata vermeden atlanır.
INSERT IGNORE INTO categories (name, description, active, created_at, updated_at) VALUES
    ('Elektrikçi',    'Tesisat, sigorta, aydınlatma ve priz arızaları.',               1, NOW(6), NOW(6)),
    ('Tesisatçı',     'Su kaçağı, gider açma, batarya ve sıhhi tesisat.',              1, NOW(6), NOW(6)),
    ('Boyacı',        'İç ve dış cephe boya, badana, alçı ve dekoratif uygulama.',     1, NOW(6), NOW(6)),
    ('Marangoz',      'Mobilya montajı, kapı, dolap ve ahşap tamiri.',                 1, NOW(6), NOW(6)),
    ('Kombi Servisi', 'Kombi bakımı, petek temizliği ve arıza tespiti.',               1, NOW(6), NOW(6)),
    ('Klima Servisi', 'Klima montajı, gaz dolumu ve periyodik bakım.',                 1, NOW(6), NOW(6)),
    ('Temizlik',      'Ev, ofis ve inşaat sonrası detaylı temizlik.',                  1, NOW(6), NOW(6)),
    ('Çilingir',      'Kapı açma, kilit değişimi ve çelik kapı servisi.',              1, NOW(6), NOW(6));
