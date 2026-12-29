# Security

Client security raises the cost of casual extraction and keeps secrets out of the repo. It does not authorize a purchase or prove a mock token. The server, when one exists, is the authorization boundary. [ADR 0007](../decisions/0007-mock-api-fixture.md) and [ADR 0012](../decisions/0012-secure-token-store.md) record that split.

## Token storage

`SecureTokenStore` in `:core:security`:

- `save(token, expiresAt)`
- `read(): StoredToken?`
- `clear()`

Android `actual` encrypts the blob with a key that never leaves the Android Keystore, and stores the ciphertext in app-private storage. iOS `actual` writes the token to the Keychain as a generic password, `kSecAttrAccessibleWhenUnlockedThisDeviceOnly`.

Callers in feature `:data` depend on the interface. Tests use an in-memory fake. Neither platform implementation has an automated test yet. The [testing strategy](testing-strategy.md) describes the ones planned.

A third-party wrapper is not selected. Adding one requires a new ADR.

## Session

`SessionState` is `Restoring`, `Anonymous`, `Authenticated(expiresAt)`, or `Expired`. The shell shows a loading state while the value is `Restoring`. The domain clock comparison uses the stored expiry. `SessionController.expire()` clears the store for a 401, but nothing calls it yet, because no server issues one. Expiry is a client hint. A future server can revoke a token earlier.

Logout and expiry both call `clear()` and drop the signed-in stacks. The unfinished checkout form holds an address, so it is kept in memory only. `:bootstrap` forgets it whenever the session is not `Authenticated`, and a placed order forgets it too. Cart and wishlist stay on the device for the same shopper. A later login with a different email clears the cart, wishlist, and local orders so the next shopper does not see the previous shopper's lists or history.

## Handling rules

- Tokens, passwords, card data, and authorization headers are not log arguments.
- Log messages use an event name and a non-secret id.
- `local.properties`, keystores, `.env`, and API keys stay untracked. `.gitignore` already excludes them.
- The mock access token format is `mock.access.<scenario>`, defined in [mock API](mock-api.md), so a leak is obvious and is not a real credential.
- Inputs are validated in the domain layer before they are stored or sent.
- Certificate pinning is out of scope until a real host exists. Pinning a mock host would pretend there is a production channel.

Orders, with the delivery address, are saved in the app's database. It is private to the app but not encrypted, and Android's default device backup is not turned off, so it can be part of a backup.

The store API receives search words, product ids, and quantities. It receives no name, email, address, or password.

## Client and server

| Concern | Client | Server |
|---|---|---|
| Hold the access token | Yes, in the secure store | Issues and revokes it |
| Decide catalog visibility | Display what the API returned | Authorize the query |
| Price an order | Display and sum the lines it was given | Charge the authoritative price |
| Validate a card | Collect and send to a processor later | Approve payment |
| Mock login | Accept the fixture rules | Not represented |

Payment-card handling is not part of the first checkout slice. Checkout records a payment method id issued by the mock. Raw PAN and CVC are not modeled.

## Binary hardening

Android Release builds use R8 to shrink and rename code and to drop unused resources. The libraries ship the keep rules they need, and the app adds none. Keep `androidApp/build/outputs/mapping/release/mapping.txt` for every published version, because crash reports cannot be read without it. Symbol stripping on iOS is not reviewed yet. Hardening is not a substitute for the token boundary above.
