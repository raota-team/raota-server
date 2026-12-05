-- 라멘 종류로 거른 라운지 피드(최신순·공감순)가 종류 안에서 정렬 순서대로 필요한 행만 읽게 한다.
-- 종류 칼럼이 없는 피드 인덱스로는 기록이 적은 종류를 고를수록 공개 기록을 더 많이 건너뛴다(0건이면 전부).
ALTER TABLE tb_v2_ramen_log
    ADD KEY idx_v2_ramen_log_feed_type_latest (ramen_type, visibility, deleted_at, created_at, id),
    ADD KEY idx_v2_ramen_log_feed_type_likes (ramen_type, visibility, deleted_at, like_count, id);
