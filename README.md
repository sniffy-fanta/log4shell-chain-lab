# Log4Shell Chain Lab

2026년 B팀의 [AWS 프로젝트](https://github.com/TeamB-ExploitChain/Project_Team_B)를 개인 PC에서 실행하도록 옮긴 버전입니다. Spring Boot 웹에서 가입하고 로그인하면 내부 API와 MySQL을 거쳐 게시판을 이용할 수 있습니다. Log4j2는 2.26.1로 업데이트했습니다. 과거의 Log4Shell 실습은 포함하지 않습니다.

> **로컬 학습 전용** · 기존 일반 회원 인증은 비밀번호를 평문으로 저장합니다. 가상의 이메일과 일회용 비밀번호만 사용하세요. 인터넷에 공개하거나 운영 데이터에 연결하지 마세요.

## 시작

Docker Engine과 Compose v2 또는 Docker Desktop의 Linux 컨테이너 모드가 필요합니다. 첫 빌드는 인터넷에서 Java 17 이미지, Gradle과 의존성, MySQL 8.0을 받습니다.

~~~bash
git clone https://github.com/sniffy-fanta/log4shell-chain-lab.git
cd log4shell-chain-lab
docker compose up -d --build
docker compose ps
~~~

네 서비스가 healthy가 되면 [홈](http://127.0.0.1:9000/)에서 [회원가입](http://127.0.0.1:9000/signup) 후 로그인합니다. [게시판](http://127.0.0.1:9000/board)에는 예시 글 세 개가 있습니다. 최초 실행 시 DB 초기화와 서버 시작에 시간이 걸립니다. 연결되지 않으면 포트 9000 사용 여부와 `docker compose logs --tail=80`을 확인하세요.

## 서비스 구성

~~~mermaid
flowchart LR
  B[127.0.0.1] -->|9000| W[public-web]
  W -->|8081| A[public-data-api]
  A -->|public_app| D[(MySQL projectdb)]
  M[admin-web 18080] -->|admin_app| D
~~~

| Docker 네트워크 | 연결된 서비스 |
|---|---|
| public-network | public-web |
| private-network · internal | public-web, public-data-api, admin-web |
| db-network · internal | public-data-api, admin-web, db |

공개 웹에만 호스트 포트를 연결합니다. 웹에는 DB 접속 정보가 없으며 API는 users와 posts에만 읽기·쓰기 권한이 있습니다. 관리자 계정은 admin_users, users, posts만 조회합니다. 같은 네트워크의 컨테이너끼리는 양방향 통신이 가능하며 AWS 보안 그룹의 개별 규칙까지 구현하지는 않습니다.

[기존 AWS 구성](docs/aws-baseline.md) · [네트워크 구축기](https://sniffy-fanta.tistory.com/136) · [서버 구축기](https://sniffy-fanta.tistory.com/138)

## 확인과 종료

Bash, curl, OpenSSL이 있는 환경에서 `bash verify.sh`로 내부 관리자 로그인, 포트 분리, 웹 가입과 로그인, 예시 글 조회, 첨부파일 전송 및 게시글 CRUD를 확인합니다. 테스트는 임시 회원과 글을 만들며 성공 시 삭제합니다. 실패하면 테스트 데이터가 남을 수 있습니다. 관리자 웹은 호스트에 열리지 않습니다. 최초 DB 초기화 시 local_admin 비밀번호와 서비스별 인증 정보가 자동 생성됩니다.

~~~bash
docker compose down
docker compose up -d --build
~~~

위 명령은 컨테이너를 교체하고 DB와 첨부파일을 유지합니다. DB와 자격 증명 볼륨은 함께 보관하세요. **모든 로컬 실습 데이터를 지우고 처음부터 시작할 때만** `docker compose down -v`를 사용하세요.

## 구현

기존 Gradle 멀티 모듈과 Spring Boot 2.7.18을 사용합니다. 공통 Dockerfile에서 세 JAR을 빌드하고 각 서비스가 해당 모듈을 실행합니다. 관리자 고정 키를 환경변수로 분리하고 관리자 로그인 시 비밀번호 일치 조건과 게시판 정렬 허용 목록을 적용했습니다. 원본 AWS 키, 운영 DB 덤프, 백업과 기존 배포 파일은 포함하지 않습니다.
