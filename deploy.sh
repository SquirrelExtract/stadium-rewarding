#!/usr/bin/env bash
# Deploys app.jar to an Elastic Beanstalk environment.
# Usage: ./deploy.sh staging|production   (needs AWS credentials and DEPLOY_BUCKET set)
set -euo pipefail

TARGET="${1:?Usage: deploy.sh staging|production}"
BUCKET="${DEPLOY_BUCKET:?DEPLOY_BUCKET is not set}"
APP_NAME="stadium-rewarding"
ENV_NAME="${APP_NAME}-${TARGET}"
VERSION="${GITHUB_SHA:-local}-$(date +%Y%m%d%H%M%S)"

[ -f app.jar ] || { echo "app.jar not found"; exit 1; }

# Elastic Beanstalk (Java SE) runs the command in Procfile.
echo "web: java -jar app.jar" > Procfile
zip -q "bundle-${VERSION}.zip" app.jar Procfile

aws s3 cp "bundle-${VERSION}.zip" "s3://${BUCKET}/${APP_NAME}/${VERSION}.zip"

aws elasticbeanstalk create-application-version \
  --application-name "$APP_NAME" \
  --version-label "$VERSION" \
  --source-bundle "S3Bucket=${BUCKET},S3Key=${APP_NAME}/${VERSION}.zip"

aws elasticbeanstalk update-environment \
  --environment-name "$ENV_NAME" \
  --version-label "$VERSION"

aws elasticbeanstalk wait environment-updated \
  --environment-names "$ENV_NAME"

echo "Deployed version ${VERSION} to ${ENV_NAME}"
