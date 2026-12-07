\set ON_ERROR_STOP on
-- Synthetic fixture preparation only. No AI/manual acceptance case is executed by this file.
-- psql -v confirm_disposable=YES -v fixture_user_id=<verified synthetic user> [-v variant=small] [-v apply=true] -f ...
\if :{?confirm_disposable}
\else
  \echo 'Refused: set confirm_disposable=YES for an isolated database.'
  DO $$ BEGIN RAISE EXCEPTION 'Refused: fixture preparation prerequisites are missing or not acknowledged'; END $$;
\endif
SELECT :'confirm_disposable' = 'YES' AS acknowledged \gset
\if :acknowledged
\else
  DO $$ BEGIN RAISE EXCEPTION 'Refused: fixture preparation prerequisites are missing or not acknowledged'; END $$;
\endif
\if :{?fixture_user_id}
\else
  \echo 'Refused: fixture_user_id is required.'
  DO $$ BEGIN RAISE EXCEPTION 'Refused: fixture preparation prerequisites are missing or not acknowledged'; END $$;
\endif
\if :{?variant}
\else
  \set variant base
\endif
\if :{?apply}
\else
  \set apply false
\endif
BEGIN;
CREATE TEMP TABLE s103_settings ON COMMIT DROP AS
SELECT :'fixture_user_id'::bigint AS user_id, :'variant'::text AS variant,
       (date_trunc('week', now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date + 7) AS week_start;
CREATE TEMP TABLE s103_manifest(alias text, recipe_id bigint, expected_role text) ON COMMIT DROP;
DO $$
DECLARE
 u bigint; v text; week date; cu bigint; ca bigint; unitid bigint; peanut bigint;
 plant bigint; nuts bigint; cilantro bigint; meat bigint; rid bigint; planid bigint; r record;
BEGIN
 SELECT user_id,variant,week_start INTO u,v,week FROM s103_settings;
 IF v NOT IN ('base','small') THEN RAISE EXCEPTION 'variant must be base or small'; END IF;
 IF NOT EXISTS (SELECT 1 FROM users WHERE id=u AND role='MEMBER' AND status='ACTIVE' AND email_verified_at IS NOT NULL
   AND (email LIKE '%@pa5-fixture.invalid' OR email LIKE '%@review.local')) THEN
   RAISE EXCEPTION 'Need an ACTIVE verified synthetic MEMBER (@pa5-fixture.invalid or @review.local)';
 END IF;
 IF EXISTS (SELECT 1 FROM recipes WHERE status='PUBLISHED') OR EXISTS (SELECT 1 FROM ingredients WHERE name LIKE 'PA5-S103%') THEN
   RAISE EXCEPTION 'Use a fresh isolated catalogue; refusing to reset or alter existing recipes';
 END IF;
 IF EXISTS (SELECT 1 FROM meal_plans WHERE user_id=u AND week_start=week) THEN
   RAISE EXCEPTION 'The fixture week must be empty';
 END IF;
 INSERT INTO cuisines(name,slug) VALUES ('PA5-S103 Việt Nam','pa5-s103-viet-nam') RETURNING id INTO cu;
 INSERT INTO categories(name,slug) VALUES ('PA5-S103 Món chính','pa5-s103-main') RETURNING id INTO ca;
 INSERT INTO units(code,name_vi,unit_type) VALUES ('PA5S103_G','gam fixture','MASS') RETURNING id INTO unitid;
 INSERT INTO allergens(code,name_vi) VALUES ('PA5S103_PEANUT','Đậu phộng fixture') RETURNING id INTO peanut;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('PA5-S103 rau', f_unaccent(lower('PA5-S103 rau')),'PLANT') RETURNING id INTO plant;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('PA5-S103 đậu phộng', f_unaccent(lower('PA5-S103 đậu phộng')),'PLANT') RETURNING id INTO nuts;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('PA5-S103 ngò', f_unaccent(lower('PA5-S103 ngò')),'PLANT') RETURNING id INTO cilantro;
 INSERT INTO ingredients(name,name_normalized,kind) VALUES ('PA5-S103 thịt', f_unaccent(lower('PA5-S103 thịt')),'MEAT') RETURNING id INTO meat;
 INSERT INTO ingredient_allergens(ingredient_id,allergen_id) VALUES (nuts,peanut);
 UPDATE users SET diet_type='VEGETARIAN', household_size=4,max_cook_time_minutes=45 WHERE id=u;
 INSERT INTO user_allergens(user_id,allergen_id) VALUES (u,peanut);
 INSERT INTO user_excluded_ingredients(user_id,ingredient_id) VALUES (u,cilantro);
 INSERT INTO user_preferred_cuisines(user_id,cuisine_id) VALUES (u,cu);
 FOR r IN SELECT * FROM (VALUES
   ('safe-breakfast-1','PLANT',true,'PUBLISHED',20,false),
   ('safe-breakfast-2','PLANT',true,'PUBLISHED',20,false),
   ('safe-breakfast-3','PLANT',true,'PUBLISHED',20,false),
   ('safe-lunch-1','PLANT',false,'PUBLISHED',20,false),
   ('safe-lunch-2','PLANT',false,'PUBLISHED',20,false),
   ('safe-lunch-3','PLANT',false,'PUBLISHED',20,false),
   ('negative-peanut','PEANUT',true,'PUBLISHED',20,false),
   ('negative-excluded','CILANTRO',true,'PUBLISHED',20,false),
   ('negative-meat','MEAT',true,'PUBLISHED',20,false),
   ('negative-time','PLANT',true,'PUBLISHED',60,false),
   ('negative-unpublished','PLANT',true,'DRAFT',20,false),
   ('negative-archived','PLANT',true,'ARCHIVED',20,false),
   ('negative-snack','PLANT',false,'PUBLISHED',20,true)
 ) AS x(alias,ingredient,breakfast,status,minutes,snack)
 LOOP
   INSERT INTO recipes(author_id,title,description,cuisine_id,category_id,difficulty,servings,prep_time_minutes,cook_time_minutes,
     status,published_at,for_breakfast,for_lunch,for_dinner,is_snack)
   VALUES (u,'PA5-S103 '||r.alias,'Synthetic fixture only',cu,ca,'EASY',4,5,r.minutes-5,
     CASE WHEN v='small' AND r.alias='safe-breakfast-3' THEN 'ARCHIVED' ELSE r.status END,
     CASE WHEN r.status IN ('PUBLISHED','ARCHIVED') THEN now() END,
     r.breakfast AND NOT r.snack,NOT r.breakfast AND NOT r.snack,NOT r.breakfast AND NOT r.snack,r.snack)
   RETURNING id INTO rid;
   INSERT INTO recipe_ingredients(recipe_id,ingredient_id,unit_id,quantity,position)
   VALUES (rid,CASE r.ingredient WHEN 'PEANUT' THEN nuts WHEN 'CILANTRO' THEN cilantro WHEN 'MEAT' THEN meat ELSE plant END,unitid,100,1);
   INSERT INTO recipe_steps(recipe_id,position,content) VALUES (rid,1,'Nấu chín nguyên liệu fixture.');
   INSERT INTO s103_manifest VALUES (r.alias,rid,CASE WHEN r.alias LIKE 'safe-%' THEN 'eligible subject to selected meal/small variant' ELSE 'must be excluded' END);
 END LOOP;
 INSERT INTO meal_plans(user_id,week_start) VALUES (u,week) RETURNING id INTO planid;
 INSERT INTO meal_plan_items(meal_plan_id,day_of_week,meal,recipe_id,recipe_name_snapshot,servings,source)
 SELECT planid,1,'LUNCH',recipe_id,'PA5-S103 safe-lunch-1',4,'MANUAL' FROM s103_manifest WHERE alias='safe-lunch-1';
END $$;
SELECT * FROM s103_settings;
SELECT * FROM s103_manifest ORDER BY alias;
-- Preparation sanity only: this query mirrors hard-filter data, not the application's AI generation.
SELECT count(*) AS safe_breakfast_count FROM recipes r
WHERE r.title LIKE 'PA5-S103%' AND r.status='PUBLISHED' AND r.for_breakfast AND NOT r.is_snack AND r.total_time_minutes<=30
AND NOT EXISTS(SELECT 1 FROM recipe_ingredients ri JOIN ingredients i ON i.id=ri.ingredient_id
 WHERE ri.recipe_id=r.id AND (i.kind='MEAT' OR i.name IN ('PA5-S103 đậu phộng','PA5-S103 ngò')));
\if :apply
  COMMIT;
  \echo 'Synthetic fixture applied. Retain the manifest; destroy the disposable volume after the run.'
\else
  ROLLBACK;
  \echo 'Preparation check rolled back. No case execution or acceptance result claimed.'
\endif
