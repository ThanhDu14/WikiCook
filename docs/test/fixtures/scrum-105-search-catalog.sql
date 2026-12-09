\set ON_ERROR_STOP on
-- SCRUM-105 synthetic catalogue for UC-020-01 manual cases. Disposable database only. It executes no case.
-- psql -v confirm_disposable=YES -v fixture_user_id=<verified synthetic MEMBER> [-v apply=true] -f ...
\if :{?confirm_disposable}
\else
  DO $$ BEGIN RAISE EXCEPTION 'Refused: set confirm_disposable=YES for an isolated database'; END $$;
\endif
SELECT :'confirm_disposable' = 'YES' AS acknowledged \gset
\if :acknowledged
\else
  DO $$ BEGIN RAISE EXCEPTION 'Refused: confirm_disposable must be YES'; END $$;
\endif
\if :{?fixture_user_id}
\else
  DO $$ BEGIN RAISE EXCEPTION 'Refused: fixture_user_id is required'; END $$;
\endif
\if :{?apply}
\else
  \set apply false
\endif
BEGIN;
CREATE TEMP TABLE s105_settings ON COMMIT DROP AS SELECT :'fixture_user_id'::bigint AS user_id;
CREATE TEMP TABLE s105_manifest(alias text, recipe_id bigint, status text) ON COMMIT DROP;
DO $$
DECLARE
 u bigint; cu bigint; ca bigint; g bigint; peanut bigint; rid bigint; r record; n int;
 i_bo bigint; i_phong bigint; i_ca bigint; i_tom bigint; i_sa bigint; i_ga bigint; i_dau bigint; i_cachua bigint;
 i_rau bigint; i_lac bigint; i_trung bigint;
BEGIN
 SELECT user_id INTO u FROM s105_settings;
 IF NOT EXISTS (SELECT 1 FROM users WHERE id=u AND role='MEMBER' AND status='ACTIVE' AND email_verified_at IS NOT NULL
   AND (email LIKE '%@pa5-fixture.invalid' OR email LIKE '%@review.local')) THEN
   RAISE EXCEPTION 'Need an ACTIVE verified synthetic MEMBER (@pa5-fixture.invalid or @review.local)';
 END IF;
 IF EXISTS (SELECT 1 FROM recipes) OR EXISTS (SELECT 1 FROM ingredients) THEN
   RAISE EXCEPTION 'Use a fresh isolated catalogue; refusing to alter existing recipes or ingredients';
 END IF;
 SELECT id INTO cu FROM cuisines WHERE slug='viet-nam';
 IF cu IS NULL THEN RAISE EXCEPTION 'Seed cuisine viet-nam is missing'; END IF;
 INSERT INTO categories(name,slug) VALUES ('Món chính','mon-chinh') RETURNING id INTO ca;
 SELECT id INTO g FROM units WHERE unit_type='MASS' ORDER BY id LIMIT 1;
 SELECT id INTO peanut FROM allergens WHERE code='PEANUT';
 IF peanut IS NULL THEN RAISE EXCEPTION 'Seed allergen PEANUT is missing'; END IF;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('thịt bò',f_unaccent(lower('thịt bò')),'MEAT') RETURNING id INTO i_bo;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('bánh phở',f_unaccent(lower('bánh phở')),'PLANT') RETURNING id INTO i_phong;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('cá lóc',f_unaccent(lower('cá lóc')),'SEAFOOD') RETURNING id INTO i_ca;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('tôm',f_unaccent(lower('tôm')),'SEAFOOD') RETURNING id INTO i_tom;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('sả',f_unaccent(lower('sả')),'PLANT') RETURNING id INTO i_sa;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('thịt gà',f_unaccent(lower('thịt gà')),'MEAT') RETURNING id INTO i_ga;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('đậu hũ',f_unaccent(lower('đậu hũ')),'PLANT') RETURNING id INTO i_dau;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('cà chua',f_unaccent(lower('cà chua')),'PLANT') RETURNING id INTO i_cachua;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('rau củ',f_unaccent(lower('rau củ')),'PLANT') RETURNING id INTO i_rau;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('đậu phộng',f_unaccent(lower('đậu phộng')),'PLANT') RETURNING id INTO i_lac;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('trứng',f_unaccent(lower('trứng')),'EGG') RETURNING id INTO i_trung;
 INSERT INTO ingredient_allergens(ingredient_id,allergen_id) VALUES (i_lac,peanut);
 -- alias, title, status, difficulty, minutes, ingredient ids
 FOR r IN SELECT * FROM (VALUES
   ('pho-bo','Phở bò S105','PUBLISHED','MEDIUM',60,ARRAY[i_bo,i_phong]),
   ('canh-chua-ca','Canh chua cá S105','PUBLISHED','EASY',25,ARRAY[i_ca]),
   ('canh-chua-tom','Canh chua tôm S105','PUBLISHED','EASY',25,ARRAY[i_tom]),
   ('ga-rang','Gà rang gừng S105','PUBLISHED','EASY',35,ARRAY[i_ga,i_sa]),
   ('dau-hu','Đậu hũ sốt cà chua S105','PUBLISHED','EASY',20,ARRAY[i_dau,i_cachua]),
   ('salad','Salad rau củ S105','PUBLISHED','EASY',10,ARRAY[i_rau]),
   ('goi-lac','Gỏi đậu phộng S105','PUBLISHED','EASY',15,ARRAY[i_lac,i_rau]),
   ('trung-chien','Trứng chiên S105','PUBLISHED','EASY',10,ARRAY[i_trung]),
   ('draft-pho-chay','Phở chay nháp S105','DRAFT','EASY',30,ARRAY[i_rau]),
   ('pending-banh-xeo','Bánh xèo chờ duyệt S105','PENDING','MEDIUM',40,ARRAY[i_trung,i_rau])
 ) AS x(alias,title,status,diff,minutes,ing)
 LOOP
   INSERT INTO recipes(author_id,title,description,cuisine_id,category_id,difficulty,servings,prep_time_minutes,cook_time_minutes,
     status,published_at,submitted_at,for_lunch,for_dinner)
   VALUES (u,r.title,'Synthetic SCRUM-105 fixture',cu,ca,r.diff,4,5,r.minutes-5,r.status,
     CASE WHEN r.status='PUBLISHED' THEN now() END, CASE WHEN r.status='PENDING' THEN now() END,true,true)
   RETURNING id INTO rid;
   n := 0;
   FOR i IN 1..array_length(r.ing,1) LOOP
     INSERT INTO recipe_ingredients(recipe_id,ingredient_id,unit_id,quantity,position) VALUES (rid,r.ing[i],g,100,i);
   END LOOP;
   INSERT INTO recipe_steps(recipe_id,position,content) VALUES (rid,1,'Nấu chín nguyên liệu fixture.');
   INSERT INTO s105_manifest VALUES (r.alias,rid,r.status);
 END LOOP;
 -- 25 filler recipes so that a keyword matches more than one page (pageSize 20)
 FOR n IN 1..25 LOOP
   INSERT INTO recipes(author_id,title,description,cuisine_id,category_id,difficulty,servings,prep_time_minutes,cook_time_minutes,status,published_at,for_lunch)
   VALUES (u,'Cơm trộn S105 số '||lpad(n::text,2,'0'),'Synthetic SCRUM-105 fixture',cu,ca,'EASY',2,5,10,'PUBLISHED',now()-make_interval(mins=>n),true)
   RETURNING id INTO rid;
   INSERT INTO recipe_ingredients(recipe_id,ingredient_id,unit_id,quantity,position) VALUES (rid,i_rau,g,100,1);
   INSERT INTO recipe_steps(recipe_id,position,content) VALUES (rid,1,'Trộn đều.');
   INSERT INTO s105_manifest VALUES ('filler-'||lpad(n::text,2,'0'),rid,'PUBLISHED');
 END LOOP;
 UPDATE recipes SET search_vector = f_recipe_search_vector(id) WHERE status='PUBLISHED';
END $$;
SELECT status, count(*) FROM s105_manifest GROUP BY status ORDER BY status;
SELECT count(*) FILTER (WHERE search_vector IS NULL) AS missing_vector, count(*) AS published FROM recipes WHERE status='PUBLISHED';
SELECT alias, recipe_id, status FROM s105_manifest WHERE alias NOT LIKE 'filler-%' ORDER BY recipe_id;
\if :apply
  COMMIT;
  \echo 'SCRUM-105 fixture applied. Retain the manifest above; destroy the disposable volume after the run.'
\else
  ROLLBACK;
  \echo 'Rolled back (default). Re-run with -v apply=true to commit.'
\endif
