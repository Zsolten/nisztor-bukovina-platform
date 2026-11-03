# Cloudflare Workers trial

This branch deploys the existing Vite frontend and an `/api` proxy to Cloudflare.
The Spring Boot backend and PostgreSQL remain on Railway. The default API origin
matches `frontend/vercel.json`; it is not a separate test database. Writes from
the trial frontend affect that backend's data.

## Git deployment

Push `chore/cloudflare-trial` and select it as the Cloudflare production branch
for this separate Worker. Keep the existing Vercel production branch and domain.

With the Cloudflare root directory set to `frontend`:

| Setting | Value |
| --- | --- |
| Project name | `nisztor-bukovina-platform` |
| Build command | `npm ci && npm run build` |
| Deploy command | `npx wrangler deploy` |
| Preview command | `npx wrangler preview` |
| Build variable | `NODE_VERSION=24` |

If the root directory remains the repository root, prefix each command with
`cd frontend && `.

Copy the existing browser Maps build settings (`VITE_GOOGLE_MAPS_API_KEY` and,
if used, `VITE_GOOGLE_MAPS_MAP_ID`). Allow the trial hostname in the browser key's
website restrictions. Do not copy backend secrets into frontend build variables.

`API_ORIGIN` is configured in `frontend/wrangler.jsonc`. Static files and React
routes use the assets binding; only `/api` and `/api/*` run the proxy first.
API responses are not cached. Static security headers mirror the Vercel config.

## Local validation

From `frontend`:

```sh
npm ci
npm run build
npx wrangler deploy --dry-run
npx wrangler dev
```

Check the printed local URL: `/hu` and a nested React route should return HTML;
`/api/guesthouses?lang=hu` should return JSON from Railway. Local API calls also
use the configured real backend. Do not submit trial bookings to production.

After deploying, check direct navigation, refresh, public data, admin login, map
loading, and response headers on the `workers.dev` URL. Keep the existing domain
on Vercel until this is verified. Booking email links continue to use Railway's
`APP_PUBLIC_BASE_URL` and `APP_ADMIN_BASE_URL`; do not change them just for this
trial, since that would affect the existing site as well.
