# AHSAN TOPUP BD — build and deployment notes

## What is included in this ZIP

- AHSAN TOPUP BD React/Vite customer website and a separate admin entry point for its existing admin panel.
- Existing customer accounts, order history, wallet, category/product management, banners, notices, support and integrations screens.
- Google sign-in button through Supabase OAuth (provider setup is required; see below).
- Manual bKash and Rocket checkout on the product order page.
- The supplied bKash and Rocket receiving number `01719503009` is prefilled in the payment settings migration.
- Checkout asks for the Free Fire Player UID and, for manual mobile payments, the payment transaction ID. Orders stay unpaid/pending until an administrator verifies them.

## Project packaging note

The project-builder metadata and previous local environment file are excluded from this package. The public site bundle is ordinary Vite/React output.

## Required setup before deployment

This project is connected to Supabase. A ZIP alone cannot contain a working live database, OAuth client credentials, payment gateway credentials, or an admin identity. Do not publish until these setup steps are completed.

1. In the Supabase project used by this site, apply every SQL file in `supabase/migrations/` in filename order. The new migration is `20261130120000_enable_bkash_rocket_order_payments.sql`.
2. Set the deployment environment variables:
   - `VITE_SUPABASE_URL`
   - `VITE_SUPABASE_ANON_KEY`
   Use the project's public anon key only. Never put a Supabase service-role key in frontend `.env` or browser code.
3. In Supabase Dashboard → Authentication → Providers → Google, enable Google and enter the Google OAuth Client ID and Client Secret. In Google Cloud Console, configure the authorized redirect URI shown by Supabase. Add the production website URL to Supabase Authentication → URL Configuration → Site URL and Redirect URLs.
4. Sign in using the intended administrator account and confirm it is listed in the Supabase `admins` table. Do not make a public self-service admin registration path.
5. In Admin Panel → Settings/Payment, confirm the bKash and Rocket numbers and enabled switches. These are manual personal-account payments, not an API-based automatic gateway.
6. Test with a low-value test order. Confirm that the customer can submit a UID and transaction ID, that the order appears in Admin Panel → Orders, and that an administrator manually verifies the payment before marking the order as paid/processing/delivered.

## Payment limitation

The included bKash and Rocket flow is **manual verification**: customers send the amount to the configured number and submit the transaction ID. It does not automatically debit a customer, confirm a payment with bKash/Rocket, or trigger automatic game top-up. True automatic payment confirmation requires an approved merchant account and the provider's official API credentials, callback/webhook configuration, and a secure server-side integration. Never collect a customer's PIN, OTP, or account password.

## Run on Windows PC

1. Install Node.js LTS and extract this ZIP to a normal folder.
2. Copy `.env.example` to `.env` and fill in the Supabase URL and public anon key.
3. Double-click `RUN_CUSTOMER_WEBSITE.bat` for the customer website.
4. Double-click `RUN_ADMIN_PANEL.bat` for the separate admin panel.
5. Keep the opened terminal window running while you use the local site. Closing it stops the local server.

## Separate customer website and admin panel

- Customer website: `http://localhost:5173/`
- Separate admin app: `http://localhost:5173/admin.html`
- Both are built as separate HTML entry points and share the same Supabase backend.
- Admin access is controlled by the Supabase `admins` table. The separate admin URL is not a substitute for database authorization.

## Build locally

```bash
npm ci
npm run typecheck
npm run lint
npm run build
```

Deploy both generated entry points and all assets in the generated `dist/` folder to your hosting provider after configuring the environment variables and Supabase settings.
