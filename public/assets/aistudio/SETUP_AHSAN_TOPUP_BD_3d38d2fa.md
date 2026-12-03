# AHSAN TOP UP BD — build and deployment notes

## What is included in this ZIP

- Existing AHSAN TOP UP BD React/Vite website and its existing admin panel.
- Existing customer accounts, order history, wallet, category/product management, banners, notices, support and integrations screens.
- Google sign-in button through Supabase OAuth (provider setup is required; see below).
- Manual bKash and Rocket checkout on the product order page.
- The supplied bKash and Rocket receiving number `01719503009` is prefilled in the payment settings migration.
- Checkout asks for the Free Fire Player UID and, for manual mobile payments, the payment transaction ID. Orders stay unpaid/pending until an administrator verifies them.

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

## Build locally

```bash
npm ci
npm run typecheck
npm run lint
npm run build
```

Deploy the generated `dist/` folder to your hosting provider after configuring the environment variables and Supabase settings.
