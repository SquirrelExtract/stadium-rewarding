# CI/CD Setup Guide

The pipeline file is `.github/workflows/ci-cd.yml`. It builds and tests on every push and pull request,
then deploys to staging and (after approval) production when code reaches `main`.

## A. Put the project on GitHub (needed for the build stages)
1. Create an empty repository on github.com (for example `stadium-rewarding`).
2. In the project folder run:
   ```
   git init
   git add .
   git commit -m "Add Rewarding App with CI pipeline"
   git branch -M main
   git remote add origin https://github.com/<your-username>/stadium-rewarding.git
   git push -u origin main
   ```
3. Open the **Actions** tab. The `build-test` job should run and turn green.
   The deploy jobs will fail until Part B is finished; that is expected.

## B. Connect AWS (needed for the deploy stages)
1. **S3 bucket:** create one to hold the app bundles.
2. **Elastic Beanstalk:** create an application named `stadium-rewarding` with two environments,
   `stadium-rewarding-staging` and `stadium-rewarding-production`, both on the Java 17 (Corretto) platform.
3. **Database:** create an RDS PostgreSQL database for each environment.
4. **Environment properties** (Configuration > Updates, monitoring, and logging > Environment properties), on each environment:
   `SPRING_PROFILES_ACTIVE=prod`, `DB_URL=jdbc:postgresql://<host>:5432/<db>`, `DB_USER`, `DB_PASSWORD`.
5. **Deploy role:** create an IAM role that GitHub can assume through OpenID Connect
   (identity provider `token.actions.githubusercontent.com`), allowed to use S3 and Elastic Beanstalk.
6. In the GitHub repo, go to Settings > Secrets and variables > Actions and add:
   - Secret `AWS_DEPLOY_ROLE`: the ARN of the role above
   - Variable `DEPLOY_BUCKET`: the S3 bucket name
   - Variable `STAGING_URL`: the staging environment URL (for the smoke test)
7. Settings > Environments: create `staging` and `production`. On `production`, tick
   **Required reviewers** and add yourself. This is the approval stage.
8. Settings > Branches: add a protection rule for `main` that requires a pull request and passing checks.

## C. Rolling back
In the Elastic Beanstalk console choose the environment > Application versions, select the last good version and click Deploy.
Or from the command line:
```
aws elasticbeanstalk update-environment --environment-name stadium-rewarding-production --version-label <old-version>
```

## D. Screenshots to take (a few examples are enough)
1. **Repository** on GitHub showing `.github/workflows/ci-cd.yml` and the project files.
2. **Actions tab** showing a successful run with the three jobs (`build-test`, `deploy-staging`, `deploy-production`).
3. **build-test job log** expanded at the "Build and run unit tests" step, showing `Tests run: ... Failures: 0`.
4. **Production approval prompt** ("Review pending deployments") from the `production` environment.
5. **Elastic Beanstalk console** showing the environment health as OK and the deployed version label.
6. **Browser** showing the deployed Preference page, and optionally `/actuator/health` returning `{"status":"UP"}`.
7. **Branch protection settings** for `main` (optional).

## Notes
- The app has no login. Restrict the production environment to the stadium network or a VPN in the load balancer or security group settings.
  If staging is restricted this way, the GitHub runner cannot reach it and the smoke test will fail, so allow GitHub or run that check another way.
- The dependency vulnerability check runs on pull requests only and needs the repository's dependency graph enabled (Settings > Code security).
- A code style check (mentioned in the design document) is not included yet.
