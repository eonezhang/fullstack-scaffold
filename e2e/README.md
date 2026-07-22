# Headless CMS E2E Tests

Cucumber + Playwright TypeScript tests for the main headless CMS workflows.

## Setup

```bash
npm install
npx playwright install
cp .env.example .env
```

Authenticated workflows start by opening `http://localhost:8080/health`, following the redirect to the auth server, and submitting the configured username/password. Later API calls reuse the browser session cookie and forward the gateway `XSRF-TOKEN` cookie as the `X-XSRF-TOKEN` header.

## Run

```bash
npm test
npm run test:dry-run
npm run typecheck
```

Defaults:

- `E2E_BASE_URL=http://localhost:8080`
- `E2E_AUTH_SERVER_URL=http://localhost:9000`
- `E2E_USERNAME=eonezhang`
- `E2E_PASSWORD=12345678`
- Gateway routes registration through `/users/register`
- Gateway routes CMS APIs through `/organizations/**` and `/organization-invitations/**`

## Layout

- `features/*.feature`: Gherkin workflow coverage.
- `features/step_definitions`: Cucumber steps.
- `features/support`: Playwright world, hooks, config, and API helpers.
