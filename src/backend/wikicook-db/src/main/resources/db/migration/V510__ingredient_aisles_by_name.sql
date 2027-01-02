-- The importer created thousands of ingredients without an aisle, so the shopping list put garlic and ginger under
-- "Đồ dùng khác" and oyster sauce (kind SEAFOOD, for the diet rules) under "Thịt & Thủy hải sản" (spec 040).
--
-- aisle_code_of(name) names the aisle going by the Vietnamese name, accents included. The first rule that fits wins,
-- and most rules look at how the name starts, because the head noun comes first: "nước mắm" is a sauce, "nấm đùi gà" a
-- mushroom. "A / B" goes by A. NULL when no rule fits (water, ice, tools); the list then shows "Đồ dùng khác".
-- Used by this migration and by tools/angingon-scraper/import.sql; it is a starting point that moderators correct.
CREATE FUNCTION aisle_code_of(ingredient_name TEXT) RETURNS TEXT
LANGUAGE sql IMMUTABLE AS $$
    SELECT CASE
        WHEN n ~ ('^nước( (lọc|sôi|nóng|ấm|lạnh|lã|sạch|đá|đun sôi|thật lạnh|tinh khiết|khoáng|vo gạo|luộc|cơm|phết)\M.*)?$'
                || '|^(đá|phần|topping|giấy|que|dây|lạt|vỏ chai|dụng cụ|trang trí|ăn kèm|món ăn kèm|đồ ăn kèm)\M')
            THEN NULL
        WHEN n ~ 'đông lạnh' THEN 'FROZEN'

        -- Fresh produce whose first word or a later one would fit a rule below.
        WHEN n ~ ('^đậu (bắp|que|hà lan|cô ve|cove|đũa|rồng|hũ|hủ|phụ)\M|^(tàu hũ|tàu hủ)$|^(tàu hũ|tàu hủ) (non|trắng|chiên|tươi)|^óc đậu'
                || '|^hạt (bắp|ngô)|^cơm (sầu riêng|nhãn|xoài)|^thịt (bưởi|xoài|sầu riêng)|^bơ (sáp|chín|034|nhỏ)'
                || '|^(nước )?(cốt|ép) (chanh|tắc|quất|cam|lá dứa|gừng|thơm|hành|tỏi|lựu)|^nước (chanh|cam|tắc|dừa|mía|ép|gừng|lá)\M'
                || '|^(hành|tỏi|củ hành)( (tím|tỏi|củ))? khô|^tép (tỏi|hành|sả)')
             AND n !~ '\mchay\M' THEN 'PRODUCE'

        WHEN n ~ ('\m(khô|bột|chay|sấy)\M|sa tế|hoành thánh|sủi cảo|nguyệt quế|thuốc bắc|(hành|tỏi)( \w+)? phi\M|đóng hộp|đóng lon|^ốc quế|^(miếng )?(đào|vải) ngâm'
                || '|^nước\M|^(dầu|dấm|giấm|mắm|muối|đường|gia vị|hạt|hột|tương|sốt|xốt|lagu|xì dầu|hắc xì dầu|rượu|mirin|sake|bỗng|hèm|mật|siro|sirô|si rô|syrup|corn syrup)\M'
                || '|^(bơ (đậu phộng|lạc)|gạo|nếp|bún|mì|miến|phở|bánh|nui|hủ tiếu|sợi|cháo|cơm|cốm|xôi|quẩy|tokbokki|yến mạch|ngũ cốc|granola|lúa mạch|vụn|ổ bánh|đế bánh|vỏ bánh|cốt bánh|vắt mì)\M'
                || '|^(trà|hồng trà|lục trà|túi trà|matcha|cà phê|cafe|cacao|ca cao|socola|vani|va ni|hương|tinh|giọt tinh|chiết xuất|màu|men|baking|gelatin|phèn|vôi|nhân|kẹo|thạch|sương sáo|trân châu|mứt|ô mai|xí muội|mạch nha|rau câu)\M'
                || '|^(thính|chao|hũ chao|miso|mù tạt|mayonnaise|tiêu|hồi|tiểu hồi|sao hồi|hoa hồi|bông hồi|cánh hoa hồi|hoa tiêu|quế|thanh quế|vỏ quế|đinh hương|bông đinh hương|thảo quả|trái thảo|thảo trái|ngũ vị hương|mắc khén|cà ri|cam thảo|trần bì|me|mẻ|con mẻ|cốt dừa|cốt bún|saffron|đậy phộng)\M'
                || '|^(mè|vừng|lạc|đậu|đỗ|hạnh nhân|óc chó|kỷ tử|táo đỏ|táo tàu|hồng táo|long nhãn|nhãn nhục|chà là|la hán|trái la hán|thục địa|nhân sâm|phổ tai|rong|tảo|tàu hũ|tàu hủ|váng đậu|tàu xì|hoa đậu|nụ hoa|bông hoa cúc|phồng tôm|tổ yến|yến)\M')
            THEN 'PANTRY_SPICES'

        WHEN n ~ '^(trứng (cá|tôm)|bắp (bò|heo|lợn)|lá (sách|lách))\M' THEN 'MEAT_SEAFOOD'
        WHEN n ~ '^(trứng|trứn|lòng (đỏ|trắng)|sữa|bơ|kem|bọt sữa|yaourt|pudding)\M|phô mai|cream|yogurt' THEN 'DAIRY_EGGS'

        WHEN n ~ ('^(rau|nấm|chân nấm|tai nấm|mộc nhĩ|tai mộc nhĩ|lá|củ|cà|ớt|hành|tỏi|nắm hành|đầu (trắng )?(hành|hàng)|gốc|rễ|cọng|đọt|ngọn|ngồng|thân|cành|hoa|bông|boa|nén)\M'
                || '|^(sả|xả|gừng|riềng|nghệ|ngò|mùi|hẹ|húng|tía tô|thì là|thìa là|kinh giới|ngải|bạc hà|cây bạc hà|cỏ|diếp cá|dọc mùng|thân dọc mùng|ngó|sen|cần|cải|bắp|ngô|bí|bầu|mướp|khổ qua|su|susu|súp|giá|măng|khoai|sắn|xà lách|dưa|bồn bồn|kim chi|đồ chua|mồng tơi|ngưu bàng|tóc tiên|thực phẩm tươi)\M'
                || '|^(cà chua|chanh|tắc|quất|cam|quýt|bưởi|cùi bưởi|múi mít|vỏ (cam|chanh|bưởi|quýt|thanh long)|dứa|thơm|khóm|dừa|cùi dừa|xoài|chuối|nải chuối|táo|lê|nho|ổi|mít|kiwi|lựu|đào|miếng đào|mơ|mận|cóc|khế|sấu|me|mía|đu đủ|thanh (long|trà)|dâu|việt quất|mâm xôi|phúc bồn tử|cherry|sầu riêng|mãng cầu|nhãn|vải|chôm chôm|gấc|quả|trái|chùm ruột|nhót|trám|sung|cà na|chúc|ô liu|nha đam|đác|cái thốt nốt)\M')
            THEN 'PRODUCE'

        WHEN n ~ ('\m(thịt|bò|bê|heo|lợn|gà|vịt|ngan|dê|cừu|trâu|ngựa|chim|bồ câu|cá|tôm|tép|cua|ghẹ|rạm|mực|bạch tuộc|lươn|ếch|ốc|nghêu|ngao|sò|hàu|hến|ngán|vẹm|rươi|ruốc|sá sùng|bào ngư|ba khía)\M'
                || '|^(sườn|xương|nạc|ba chỉ|giò|chân giò|chả|chà bông|mọc|nem|tré|xúc xích|lạp xưởng|jambon|pate|xá xíu|mỡ|tóp mỡ|bì|da|huyết|tiết|lòng|dồi|phèo|gan|tim|cật|bao tử|lưỡi|tai|má|mề|sụn|gân|tủy|cuống họng|khấu đuôi|hải sản|thanh cua|gạch|bóng bì|sách|tổ ong|đồ lòng)\M')
            THEN 'MEAT_SEAFOOD'
    END
      FROM (SELECT regexp_replace(lower(normalize(trim(ingredient_name), NFC)),
                                  '^((một ít|ít|hũ|hộp|gói|lon|viên|các loại|các) )+|\s*/.*$', '', 'g') AS n) AS name
$$;

-- Only ingredients nobody has given an aisle: what a moderator chose stays as it is.
UPDATE ingredients i
   SET aisle_category_id = a.id, updated_at = now()
  FROM aisle_categories a
 WHERE a.code = aisle_code_of(i.name)
   AND i.aisle_category_id IS NULL
   AND i.status = 'APPROVED';
