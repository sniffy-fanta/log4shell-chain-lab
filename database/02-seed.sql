-- Run once on an empty local test database. Duplicate usernames stop the import.
SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO users (username, password, email)
VALUES ('demo_writer', HEX(RANDOM_BYTES(24)), 'writer@example.invalid');

INSERT INTO posts (author_id, title, content) VALUES
('demo_writer', '게시판 이용 안내', '이 게시판은 로컬 테스트용입니다.'),
('demo_writer', '이번 주 스터디 일정', '토요일 오후 두 시에 모입니다.'),
('demo_writer', '다음 주 주제 추천', '다음 모임에서 다루고 싶은 주제를 알려 주세요.');

COMMIT;
