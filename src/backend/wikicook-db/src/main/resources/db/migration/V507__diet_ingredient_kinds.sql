-- Import leaves unclassified ingredients as OTHER. Keep the catalogue intact and
-- use only exact names (including accents) for these basic ingredients. Explicit
-- catalogue classifications take precedence, including after moderator edits.
CREATE VIEW diet_ingredients AS
SELECT id, name,
       CASE
           WHEN kind <> 'OTHER' THEN kind
           WHEN status <> 'APPROVED' THEN 'OTHER'
           WHEN lower(trim(name)) IN ('yến mạch', 'bột mì', 'bột mì đa dụng', 'thanh long ruột đỏ',
               'khoai tây', 'tiêu', 'ớt bột', 'cà rốt', 'cà chua', 'hành lá', 'hành tím', 'tỏi',
               'dầu ô liu', 'bột năng', 'lá chuối', 'đậu hũ', 'đậu phụ', 'rau muống') THEN 'PLANT'
           WHEN lower(trim(name)) IN ('muối', 'nước') THEN 'NEUTRAL'
           WHEN lower(trim(name)) IN ('trứng gà', 'trứng vịt', 'trứng') THEN 'EGG'
           WHEN lower(trim(name)) IN ('sữa tươi', 'sữa đặc', 'sữa tươi không đường') THEN 'DAIRY'
           ELSE 'OTHER'
       END AS kind
FROM ingredients;
