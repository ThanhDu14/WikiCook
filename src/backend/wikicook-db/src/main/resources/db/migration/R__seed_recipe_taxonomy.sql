-- Starting lists for the recipe wizard (spec 060 data-model 1, research R8): cuisines, cooking methods, equipment
-- and a few tags. Idempotent: rows that already exist (same slug, or same kind + slug) are left as they are, so
-- admins may rename or deactivate them. Categories come from the importer mapping and are not seeded here.

INSERT INTO cuisines (name, slug, position) VALUES
    ('Việt Nam', 'viet-nam', 1),
    ('Trung Hoa', 'trung-hoa', 2),
    ('Nhật Bản', 'nhat-ban', 3),
    ('Hàn Quốc', 'han-quoc', 4),
    ('Thái Lan', 'thai-lan', 5),
    ('Âu - Mỹ', 'au-my', 6)
ON CONFLICT (slug) DO NOTHING;

INSERT INTO tags (kind, name, slug, position) VALUES
    ('METHOD', 'Chiên', 'chien', 1),
    ('METHOD', 'Xào', 'xao', 2),
    ('METHOD', 'Luộc', 'luoc', 3),
    ('METHOD', 'Hấp', 'hap', 4),
    ('METHOD', 'Nướng', 'nuong', 5),
    ('METHOD', 'Kho', 'kho', 6),
    ('METHOD', 'Chiên không dầu', 'chien-khong-dau', 7),
    ('METHOD', 'Om', 'om', 8),
    ('METHOD', 'Trộn', 'tron', 9),
    ('EQUIPMENT', 'Nồi cơm điện', 'noi-com-dien', 1),
    ('EQUIPMENT', 'Nồi chiên không dầu', 'noi-chien-khong-dau', 2),
    ('EQUIPMENT', 'Lò nướng', 'lo-nuong', 3),
    ('EQUIPMENT', 'Lò vi sóng', 'lo-vi-song', 4),
    ('EQUIPMENT', 'Nồi áp suất', 'noi-ap-suat', 5),
    ('EQUIPMENT', 'Máy xay', 'may-xay', 6),
    ('EQUIPMENT', 'Chảo chống dính', 'chao-chong-dinh', 7),
    ('TAG', 'Món nhanh', 'mon-nhanh', 1),
    ('TAG', 'Ít dầu mỡ', 'it-dau-mo', 2),
    ('TAG', 'Cho bé', 'cho-be', 3),
    ('TAG', 'Ăn kiêng', 'an-kieng', 4)
ON CONFLICT (kind, slug) DO NOTHING;
