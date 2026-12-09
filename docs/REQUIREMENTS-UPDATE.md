# Atach Barber Manager — requirements update

## Authentication and barber accounts
- Exactly four provisioned barber accounts in Firebase Authentication.
- No public sign-up in the barber app.
- Account 1 is the shop owner / primary administrator.
- Account 1 can manage the display names and credentials/reset flows for accounts 2–4.
- Each account has an immutable UID and a role; UI account number is not an authorization mechanism.
- Firestore Security Rules enforce per-user access and owner-only administration. Never store plaintext passwords in Firestore.

## Barber availability
Each barber profile exposes independent states:
- `workingToday`: whether the barber is working today.
- `presence`: `IN_SHOP`, `AWAY`, or `NOT_AT_SHOP`.
- `awayReason`: `LUNCH`, `DINNER`, `OTHER_ACTIVITY`, or optional short custom reason.
- `expectedReturnAt`: optional estimated return time.
The customer app shows these states before a customer chooses a barber. Returning to the shop changes presence to `IN_SHOP`.

## Hair-oil product orders
- A separate product section in the customer app for the shop's hair oil.
- Customer order form collects only a phone number (digits only); no customer name field.
- New orders are stored centrally and are visible only to barber account 1.
- Barber accounts 2–4 must not be able to read product orders (enforced by Firestore Security Rules, not just hidden UI).
- Account 1 calls the customer to confirm the order and delivery details.
- Order states: `NEW`, `CONTACTED`, `CONFIRMED`, `CANCELLED`, `FULFILLED`.

## Important implementation constraints
- Current sign-in screen is a local UI prototype, not real Firebase authentication.
- Implement Firebase Authentication email/password sign-in for the four pre-created accounts; disable public sign-up.
- Use Firebase UID + trusted role claims / protected role documents for authorization.
- Never trust a client-supplied account number or role.
- A 10-second customer call/confirmation timeout must be enforced by trusted backend time logic, not an Android-only countdown.
