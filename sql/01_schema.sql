-- 메이플 옥션 시세 — 테이블 생성
-- Supabase SQL Editor에서 한 번 실행한다. (백엔드는 ddl-auto: validate라 테이블을 만들지 않는다)

-- 아이템: 경매장에서 거래되는 장비 한 종류
create table if not exists items (
  id          uuid primary key default gen_random_uuid(),
  created_at  timestamptz not null default now(),
  name        text not null unique,          -- 예: 고통의 근원
  category    text not null,                 -- 예: 장신구 > 펜던트
  image       text not null                  -- 아이콘 URL
);

-- 매물: 그날 경매장에 올라와 있던 물건 (수집일 기준 스냅샷)
create table if not exists listings (
  id              uuid primary key default gen_random_uuid(),
  item_id         uuid not null references items(id) on delete cascade,
  collected_date  date not null,             -- 수집한 날짜
  price           bigint not null,           -- 메소
  starforce       int not null default 0,
  potential_grade text,                      -- 레전드리 / 유니크 / 에픽 / null
  potential       text,                      -- "올스탯 +9% / 올스탯 +6% / STR +9%"
  additional      text,                      -- 에디셔널 잠재 문자열
  option_pct      int not null default 0     -- 핵심 잠재 %
);
create index if not exists listings_item_date on listings(item_id, collected_date);
create index if not exists listings_date on listings(collected_date);

-- 체결: 실제로 팔린 기록 (시세 계산용)
create table if not exists sales (
  id              uuid primary key default gen_random_uuid(),
  item_id         uuid not null references items(id) on delete cascade,
  sold_at         timestamptz not null,
  price           bigint not null,
  starforce       int not null default 0,
  potential_grade text,
  potential       text,
  option_pct      int not null default 0
);
create index if not exists sales_item_sold on sales(item_id, sold_at);

-- 관심 아이템: 사용자마다 "이 아이템을 이 조건·이 가격 이하로 사고 싶다"
create table if not exists watch_items (
  id             uuid primary key default gen_random_uuid(),
  created_at     timestamptz not null default now(),
  user_id        uuid not null references auth.users(id) on delete cascade,
  item_id        uuid not null references items(id) on delete cascade,
  max_price      bigint,                     -- 목표가 (없으면 할인율로만 추천)
  min_starforce  int not null default 0,
  min_option_pct int not null default 0,
  memo           text
);
create index if not exists watch_items_user on watch_items(user_id, created_at desc);
