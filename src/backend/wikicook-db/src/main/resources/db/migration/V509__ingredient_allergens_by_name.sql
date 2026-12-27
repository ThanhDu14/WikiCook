-- The importer created thousands of ingredients without any row in ingredient_allergens, so search, the meal planner,
-- the AI planner and the recipe page all missed allergens (011 research, open question 18; 090 FR-017).
--
-- allergen_codes_of(name) names the allergens an ingredient holds going by its Vietnamese name, accents included.
-- First the phrases that only look like an allergen are taken out ("nước mắm chay", "rau diếp cá", "khoai mì"), then
-- what is left is searched. "A / B" and "A hoặc B" hold the allergens of both. Products that usually hold an allergen
-- count as holding it (soy sauce: wheat), because a missed warning is worse than one too many.
-- Used by this migration and by tools/angingon-scraper/import.sql; it is a starting point that moderators correct.
CREATE FUNCTION allergen_codes_of(ingredient_name TEXT) RETURNS SETOF TEXT
LANGUAGE sql IMMUTABLE AS $$
    SELECT rule.code
      FROM (VALUES
        ('PEANUT',
         'cá lạc|dây lạc',
         'đậu phộng|đậu phụng|\mlạc\M|peanut'),
        ('TREE_NUT',
         -- annatto seed, not cashew
         'hạt điều (màu|đỏ)|(dầu|màu) (hạt )?điều',
         'hạnh nhân|óc chó|hạt điều|hạt dẻ|mắc ca|macca|macadamia|hồ đào|pecan|hạt phỉ|hạt thông|hazelnut|pistachio|walnut|almond|cashew|nutella|ferrero|granola|hồ trăn|các loại hạt|hạt hỗn hợp|hạt quả khô|hạt dinh dưỡng|sữa hạt'),
        ('MILK',
         'sữa (đậu nành|hạt|hạnh nhân|dừa|mẹ|thực vật)|hộp sữa$|(hàu|ghẹ|heo|mực|mờm) sữa'
             || '|bơ (đậu phộng|lạc|hạt|thực vật|sáp|chín|034)|(trái|quả|xanh) bơ|(phô mai|chocolate đen) thuần chay'
             || '|cream of tart\w*|cream tartar|kem (dừa|trang trí)|cùng kem|soda kem|kem tươi yến mạch|kem ốc quế'
             || '|(đường|siro|trân châu 3q) caramel',
         '\msữa\M|\mbơ\M|\mkem\M|phô mai|phomai|cheese|cream|butter|whey|yogurt|yaourt|yakult|mozzarella|parmesan|cheddar|mascarpone|ricotta|feta|custard|casein|ghee|caramel|socola|chocolate|sô cô la|milk|\mmilo\M|\mpudding\M|nutella|ferrero|kitkat'),
        ('EGG',
         'trứng (cá|tôm|kiến)|(cá|cá bống|mực|mực ống) trứng|trứng gà chay',
         '\mtrứng\M|ma[yj]on+ais|bông lan|\mbánh tart\M|sampa|lady ?finger'),
        ('FISH',
         'diếp cá|cá( \w+)? chay|cá sấu|con cá|kho cá|(nước )?mắm chay|mắm đậu|mắm (tôm|ruốc|tép|ba khía)|cá - mỡ|nấm hải sản',
         '\mcá\M|\mmắm\M|\mlươn\M|\mdashi\M|kamaboko|surimi|thanh cua|worcester|tuna|salmon|anchovy|hải sản'),
        ('CRUSTACEAN',
         '(tôm|phồng tôm|càng cua|chả cua) chay|mì tôm|rau (càng cua|bề bề)|xì dầu càng cua|mắt cua|bánh đa cua'
             || '|tỏi( nguyên)? tép|tép (tỏi|hành|sả)|ruốc bông|chà bông \(ruốc\)|nấm hải sản',
         '\mtôm\M|\mcua\M|\mghẹ\M|\mtép\M|\mruốc\M|bề bề|ba khía|hải sản'),
        ('MOLLUSC',
         'nấm (đùi gà ?/ ?)?(nấm )?bào ngư|dầu hào chay|ốc quế|ốc ngò|nấm hải sản',
         '\mmực\M|\mnghêu\M|\mngao\M|\msò\M|\mốc\M|\mhàu\M|\mhến\M|bạch tuộc|bạch tuột|\mđiệp\M|\mvẹm\M|dầu hào|bào ngư|tu hài|hải sản'),
        ('SOY',
         'dầu hào maggi|men ủ tempeh',
         'đậu nành|đậu hũ|đậu hủ|đậu phụ\M|đậu tương|tàu hũ|váng đậu|phù trúc|nước tương|xì dầu|tàu xì|\mchao\M|miso|tempeh|natto|tofu|maggi|teriyaki|hoisin|ponzu|gochujang|doenjang|tương ớt hàn quốc'
             || '|tương (hột|đen|bần|xay|hạt|đậu|ngọt|trụ hầu|nếp|ăn phở)|^tương$|ngâm tương$|\moreo\M'
             -- meat substitutes are mostly soy protein
             || '|(sườn( non| ống)?|bò lát|(lát )?heo( lát)?|gà lát|đùi gà|chân gà|thịt( băm)?|vịt|ham|hem|chà bông|chả( lụa| quế| chén)?) chay'),
        ('SESAME',
         'cá mè|lá vừng',
         '\mmè\M|\mvừng\M|tahini|sesame'),
        ('GLUTEN',
         -- cassava, MSG, and noodles made of rice, glass or seaweed
         '(khoai|củ|lá) mì|mì (chính|gạo|quảng|chũ|tảo bẹ|thủy tinh)|cỏ lúa mì|bột mì tinh|gia vị mì cay|men nở làm bánh mì',
         '\mmì\M|yến mạch|lúa mạch|\mnui\M|spaghetti|udon|undon|ramen|\msoba\M|somen|panko|sandwich|burger|pizza|tortilla'
             || '|bột (tẩm khô )?chiên|bánh (quy|bao|bông lan|tart|ốc quế|ngàn lớp)|bánh quẩy|\mquẩy\M|ốc quế|hoành thánh|há cảo'
             || '|\mbia\M|\mmilo\M|granola|nước tương|xì dầu|teriyaki|hoisin|ponzu|tương đen|couscous|\moreo\M|kitkat|sampa|lady ?finger|sủi cảo|vỏ bánh gối')
      ) AS rule (code, looks_like, holds)
     WHERE regexp_replace(lower(normalize(ingredient_name, NFC)), rule.looks_like, ' ', 'g') ~ rule.holds
$$;

-- Only adds rows, and only to ingredients nobody has linked yet: what a moderator entered stays as it is.
INSERT INTO ingredient_allergens (ingredient_id, allergen_id)
SELECT i.id, a.id
  FROM ingredients i
 CROSS JOIN LATERAL allergen_codes_of(i.name) AS held(code)
  JOIN allergens a ON a.code = held.code
 WHERE i.status = 'APPROVED'
   AND NOT EXISTS (SELECT 1 FROM ingredient_allergens ia WHERE ia.ingredient_id = i.id)
ON CONFLICT DO NOTHING;
