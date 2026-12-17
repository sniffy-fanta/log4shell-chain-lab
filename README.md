# Log4Shell Chain Lab

Log4Shell, network pivoting, authentication bypass, Blind SQL Injection을 한 흐름으로 연습하도록 설계한 웹 보안 CTF의 Docker 버전입니다.

이 실습 환경은 개인 PC에서만 실행하세요. 인터넷이나 공용 네트워크에 노출하지 마세요.

## 구성

```mermaid
flowchart LR
    P[Player] --> W["Public Web :9000"]
    W --> A[Data API]
    A --> D[(MySQL)]
    M[Admin Web] --> D
```

- 호스트에 포트를 공개하는 서비스는 Public Web 하나입니다.
- Data API, Admin Web, MySQL은 Docker 내부 네트워크에만 연결됩니다.
- Public Web은 Data API를 통해 데이터를 요청합니다. Data API와 Admin Web은 서로 다른 계정으로 같은 MySQL에 접속합니다.
- DB 비밀번호는 저장소에 포함하지 않고 첫 실행 시 무작위로 생성해 Docker 볼륨에 저장합니다.

## 요구 사항

- Docker Engine 또는 Docker Desktop의 Linux 컨테이너 모드
- Docker Compose v2
- 사용 가능한 로컬 포트 `9000`

최초 빌드 시 이미지와 의존성을 내려받으려면 인터넷 연결이 필요합니다. Java와 MySQL은 별도로 설치할 필요가 없습니다.

## 실행

```bash
git clone https://github.com/sniffy-fanta/log4shell-chain-lab.git
cd log4shell-chain-lab
docker compose up -d --build
```

첫 실행은 빌드와 DB 초기화에 시간이 걸릴 수 있습니다. `docker compose ps`에서 네 서비스가 모두 `healthy` 상태가 되면 브라우저에서 아래 주소를 엽니다.

```text
http://127.0.0.1:9000
```

실습을 종료할 때는 다음 명령을 사용합니다. 데이터베이스와 첨부파일은 그대로 유지됩니다.

```bash
docker compose down
```

처음 상태로 돌아가려면 아래 명령을 실행합니다. **이 프로젝트의 DB, 첨부파일, 자동 생성된 인증 정보가 모두 삭제됩니다.**

```bash
docker compose down -v
docker compose up -d --build
```

## 안전 주의사항

- 기본 바인딩은 `127.0.0.1:9000`입니다. `0.0.0.0`으로 변경하지 마세요.
- 일반 회원 비밀번호는 평문으로 저장됩니다. 실제 개인정보나 다른 서비스에서 쓰는 비밀번호를 입력하지 마세요.
- 실습 대상은 이 Compose 프로젝트에서 생성한 컨테이너로 한정하세요.

## 비밀번호와 암호화 키

처음 실행할 때 MySQL 접속용 비밀번호, 관리자 페이지 로그인용 비밀번호, 관리자 웹의 암호화 키를 각각 생성합니다. 별도로 설정할 필요는 없습니다.

같은 Docker 볼륨을 사용하면 컨테이너를 다시 시작하거나 이미지를 재빌드해도 기존 값을 유지합니다. `docker compose down -v`로 볼륨까지 삭제하면 다음 실행 시 새 값을 생성합니다.
