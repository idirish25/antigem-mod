# Android analytics rollout

[Privacy](README.md) · [Rollout plan](PLAN.md) · [Service operations](https://github.com/antigem/analytics/blob/main/docs/operations.md)

Officially signed Android stable and beta builds use [production](https://antigem-analytics.xantosh121.workers.dev/). The [staging dashboard](https://antigem-analytics-staging.xantosh121.workers.dev/) is for synthetic checks only. Each Worker has a separate D1 database, rate limiter and secrets. Deployments read collection flags from the selected GitHub environment. There is no Cloudflare credential in the Android app.

## Current setup

On December 27, 2026, [deployment #7](https://github.com/antigem/analytics/actions/runs/52123039087) activated production on revision `63480aa`. Cloudflare showed `COLLECTION_ENABLED=true`, `DECLINE_COUNTS_ENABLED=true`, `HISTORY_MONTHS=3`, the production D1 binding and the hourly trigger. Keep `START_DAY=2026-12-27` fixed across redeployments and pauses. The first day is partial. No synthetic check-ins or declines were sent to production.

[Staging](https://github.com/antigem/analytics/actions/runs/52119148304) remains closed. The GitHub repository variable `REPORT_ORIGIN` points to production. `PUBLISH_REPORTS` and `AUTO_DEPLOY` remain false. Cloudflare generates public reports on its own schedule. Future service changes require a manual run of [Actions → Cloudflare](https://github.com/antigem/analytics/actions/workflows/deploy.yml) on `main` with **production** and **deploy**.

The deployment tokens expire **December 27, 2027**. Replace them ahead of time, one environment at a time. A failed deployment does not stop the running service. Keep recovery copies of the two runtime secrets in protected storage. Losing or changing the device pepper would break recognition and deletion of existing records.

## Reproduce the setup in a new account

1. In Cloudflare, open **Workers & Pages** and configure a workers.dev subdomain if needed. Note the account ID and the subdomain. Confirm that the Worker names are available. Update the app's fixed HTTPS origin in `AndroidAnalytics.kt` if moving to a different account.
2. Open **Manage account → Account API tokens → Create Token**. Choose **Start from scratch**, open **Developer Platform**, and select **D1 → Edit** and **Workers Scripts → Edit**. Review for D1 Write and Workers Scripts Write on this account. Set an expiration and create one token per environment. These permissions can affect other D1 databases and Workers on the same account.
3. In [GitHub environments](https://github.com/antigem/analytics/settings/environments), configure `staging` and `production` separately. Restrict deployments to `main`. Use the environment's **Add environment secret** and **Add environment variable** controls for the following values.

| Name | Kind | Initial value |
| --- | --- | --- |
| `CLOUDFLARE_ACCOUNT_ID` | Variable | Account ID |
| `CLOUDFLARE_API_TOKEN` | Secret | Deployment token for this environment |
| `DEVICE_PEPPER` | Secret | Independent random 32 bytes as 64 lowercase hex characters |
| `REPORT_TOKEN` | Secret | Another independent random 32 bytes in the same format |
| `COLLECTION_ENABLED` | Variable | `false` |
| `DECLINE_COUNTS_ENABLED` | Variable | `false` |
| `HISTORY_MONTHS` | Variable | `3` |

4. Generate each runtime secret separately with a password manager or `openssl rand -hex 32`. Never copy values into code, screenshots, issues or chat. Keep the two environments independent.
5. Open [Actions → Cloudflare](https://github.com/antigem/analytics/actions/workflows/deploy.yml). Choose **Run workflow**, branch **main**, target **staging**, operation **create**. Only run create for a new database. Once successful, copy its UUID from **Cloudflare → D1 Database → antigem-analytics-staging** to the staging GitHub environment variable `D1_DATABASE_ID`.
6. Run the workflow again for **staging** with **deploy**. It runs the service tests, applies migrations and deploys the Worker, dashboard, secrets and scheduled job. Open the dashboard and check the database binding in Cloudflare. Repeat for **production** using the separate `antigem-analytics` database. Leave both switches off until the relevant rollout step.

## Before releasing the beta

1. From the analytics checkout run `pnpm test` with Node 24 or newer. From AntiGem run `./gradlew :analytics-core:testDebugUnitTest :app:compileReleaseKotlin -Pnetcap=bundle`. The bundle option avoids requiring the release workflow's pinned Netcap download metadata during a local Kotlin compile.
2. In **staging** set `START_DAY` to today's UTC date in YYYY-MM-DD format. Set both intake switches to `true` and **deploy** again. Use only synthetic IDs and the [protocol examples](https://github.com/antigem/analytics/blob/main/docs/protocol.md). Rehearse check-in, duplicate suppression, a single empty decline and deletion. Pause collection and check deletion again. Rehearse the UTC day boundary and the closed-month threshold before relying on public reports.
3. Review consent, offline use, a clean installation, an existing user, reinstall, private use and deletion on Android. Use a debug build to preview the prompt, switch and local deletion without contacting any Worker. Alpha and differently signed release builds must show no analytics UI. Confirm the official package and current certificate still match the pin before a distribution change.
4. Review privacy copy, retention, service capacity and logging. Production intake is already enabled. For a new installation only, set the production start day to the agreed UTC launch date, enable both switches and run **deploy**. A variable change alone has no effect. Enable intake before distribution because a decline is attempted once and never replayed.
5. Publish the beta separately through AntiGem's normal release process. Confirm [the public dashboard](https://antigem-analytics.xantosh121.workers.dev/) after the first closed UTC day. The scheduled job runs at minute 17 each hour. Small totals stay hidden. GitHub report archiving is a separate opt-in described in the service operations guide.

## Pause and recovery

Set `DECLINE_COUNTS_ENABLED=false` to pause decline counting or `COLLECTION_ENABLED=false` to pause both forms of intake, then redeploy. The Worker can still delete records. Pausing on the server does not stop installed clients attempting requests. To stop sending from the app, ship a client change or use the local switch. Keep deletion available to people who participated. Never change a device pepper as part of ordinary API token renewal.
