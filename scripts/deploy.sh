#!/usr/bin/env bash
# EC2에서 실행되는 배포 스크립트 (GitHub Actions가 SSM으로 실행)
# 사용법: deploy.sh <이미지 주소:태그>
set -euo pipefail

IMAGE="$1"
APP=realtime-chat-app
OLD=realtime-chat-app-old
REGION=ap-northeast-2
PARAM_PATH=/realtime-chat/prod

exists() { docker container inspect "$1" > /dev/null 2>&1; }

# 지난 배포가 중간에 끊겼다면 먼저 정리
if exists "$OLD"; then
  if exists "$APP"; then docker rm -f "$OLD" > /dev/null; else docker rename "$OLD" "$APP"; fi
fi

# 1. 새 이미지 받기 (실패해도 기존 앱은 그대로 켜져 있음)
echo "[1/5] 이미지 받기"
aws ecr get-login-password --region "$REGION" \
  | docker login --username AWS --password-stdin "${IMAGE%%/*}" > /dev/null 2>&1
docker pull -q "$IMAGE" > /dev/null

# 2. Parameter Store에서 운영 값 읽기 (임시 파일은 끝나면 삭제)
echo "[2/5] 운영 값 읽기"
umask 077
ENV_FILE=$(mktemp)
trap 'rm -f "$ENV_FILE"' EXIT
aws ssm get-parameters-by-path --path "$PARAM_PATH" --with-decryption --region "$REGION" \
  --query "Parameters[].[Name,Value]" --output text \
  | while IFS=$'\t' read -r name value; do echo "${name##*/}=$value"; done > "$ENV_FILE"
for key in DB_URL DB_USERNAME DB_PASSWORD JWT_SECRET_KEY; do
  grep -q "^$key=." "$ENV_FILE" || { echo "$key 값이 없습니다. 배포를 멈춥니다."; exit 1; }
done

# 여기부터 실패하면 이전 버전으로 되돌림
rollback() {
  code=$?
  rm -f "$ENV_FILE"
  if [ "$code" -ne 0 ]; then
    echo "배포 실패. 이전 버전으로 되돌립니다."
    docker rm -f "$APP" > /dev/null 2>&1 || true
    if exists "$OLD"; then
      docker rename "$OLD" "$APP"
      docker start "$APP" > /dev/null
      echo "이전 버전을 다시 켰습니다."
    else
      echo "되돌릴 이전 컨테이너가 없습니다."
    fi
  fi
}

# 3. 기존 앱 멈추기 (지우지 않고 이름만 바꿔 보관)
echo "[3/5] 기존 앱 멈추기"
if exists "$APP"; then
  trap rollback EXIT
  docker rename "$APP" "$OLD"
  docker stop "$OLD" > /dev/null
else
  trap rollback EXIT
  # 첫 배포: java -jar로 직접 켜 둔 앱 종료
  pkill -f 'java -jar app.jar' && sleep 5 || true
fi

# 4. 새 버전 켜기 (꺼지거나 재부팅되면 자동으로 다시 켜짐)
echo "[4/5] 새 버전 켜기"
docker run -d --name "$APP" \
  --restart unless-stopped \
  -p 8080:8080 \
  --env-file "$ENV_FILE" \
  -e SPRING_PROFILES_ACTIVE=prod \
  --log-opt max-size=10m --log-opt max-file=3 \
  "$IMAGE" > /dev/null

# 5. 정상인지 확인 (최대 2분)
echo "[5/5] 상태 확인"
for _ in $(seq 1 40); do
  if curl -fs -m 3 http://localhost:8080/actuator/health | grep -q '"status":"UP"'; then
    docker rm "$OLD" > /dev/null 2>&1 || true
    docker image prune -af > /dev/null 2>&1 || true
    echo "배포 성공"
    exit 0
  fi
  sleep 3
done
echo "2분 안에 정상 상태가 되지 않았습니다."
exit 1