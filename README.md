# Customer portal with a remote frontlet and a separate identity provider

A customer opens a ticket. A support agent sees it in a second browser and replies. The answer appears in the customer’s open ticket without a page reload. Other customers see only their own tickets.

**One repository, three running applications.** Clone all three [MEAK Boot 0.5.1](https://meak.dev/) projects together and start with the portal. The interface is in German.

![Anna’s customer portal showing a live support reply in the embedded ticket frontlet](docs/anna.png)

## How the applications fit together

```mermaid
flowchart LR
    B["Browser"]
    P["portal · 18702<br/>Page and navigation"]
    I["login · 18701<br/>MEAK identity provider"]
    T["tickets · 18703<br/>Frontlet and data"]
    B -->|"1 · Open portal"| P
    B -->|"2 · Sign in"| I
    I -->|"3 · OIDC redirect via browser"| P
    B <-->|"4 · Tickets, actions and SSE"| T
```

| Project | What it demonstrates | Where to look |
| --- | --- | --- |
| [portal](portal) | A protected page hosts a frontlet container without a Java dependency on the ticket service. | [HomePage.html](portal/src/main/java/de/example/portal/HomePage.html), [host configuration](portal/src/main/resources/application.properties), [OIDC client](portal/src/main/java/de/example/portal/PortalIdentityProvider.java) |
| [login](login) | MEAK acts as an OpenID Connect identity provider (IdP) with registered clients, callback URLs, user accounts and SQL-backed credentials. | [AppIDPService](login/src/main/java/de/example/login/AppIDPService.java), [IdpBootstrap](login/src/main/java/de/example/login/IdpBootstrap.java), [sign-in form](login/src/main/resources/dev/meak/auth/idp-login.html) |
| [tickets](tickets) | A remote frontlet supplies the forms and ticket list. The service checks roles, filters tickets by customer ID and sends targeted updates with `publishToUser`. | [TicketFrontlet](tickets/src/main/java/de/example/tickets/TicketFrontlet.java), [template](tickets/src/main/java/de/example/tickets/TicketFrontlet.html), [repository](tickets/src/main/java/de/example/tickets/ticket/TicketRepository.java), [schema](tickets/src/main/java/de/example/tickets/ticket/TicketSchema.java) |

The portal starts the sign-in flow. The IdP has its own signing key. The portal and ticket service share a separate key for MEAK authentication. Open the **Network** tab in your browser’s developer tools to see frontlet requests go to port 18703 while the page stays on port 18702.

## Run locally

Install JDK 21 with `keytool`, Bash, curl and OpenSSL. Ports 18701–18703 must be available. The Gradle wrappers download Gradle and the dependencies on the first build.

```bash
git clone https://github.com/berndpeltzerbartels/meak-service-portal.git
cd meak-service-portal
./build.sh
./start.sh
```

On first start, enter a password reserved for these three demo accounts. Open the [customer portal](http://localhost:18702/index.html) in a separate browser profile for each account. Tabs in the same profile share a session. Enter the username and password, then choose **Anmelden** to sign in.

1. As **anna.keller**, enter a subject (*Betreff*) and description (*Beschreibung*). Choose **Ticket absenden** to submit the ticket. Leave this window open.
2. As **lea.brandt**, select Anna’s ticket, write a reply and choose **Antwort senden**. Watch Anna’s window update.
3. As **ben.wagner**, verify that Anna’s ticket is absent. The server filters the data before sending it to the browser.

| Central sign-in | Support view |
| --- | --- |
| [![Sign-in page hosted by the separate IdP](docs/login.png)](docs/login.png) | [![Lea can see and reply to both customers’ tickets](docs/support.png)](docs/support.png) |

Press Ctrl+C to stop all three processes. Tickets, replies and credentials survive a restart.

## Add a demo account

Add an entry such as `new DemoAccount("mira.koch", "Mira Koch", "KUNDE")` to `ALL` in [DemoAccount.java](accounts/src/main/java/de/example/accounts/DemoAccount.java). Choose `KUNDE` for a customer or `SUPPORT` for an agent. All three applications compile the same account list. The `accounts` directory contains shared source code.

Stop the applications and run `./build.sh` again. In Bash, supply a password for the new account on the next start. Existing passwords stay unchanged.

```bash
read -rs -p "Password for the new account: " DEMO_PASSWORT
echo
DEMO_PASSWORT="$DEMO_PASSWORT" ./start.sh
unset DEMO_PASSWORT
```

The demo has no public registration form. The shared configuration defines roles. Only the IdP manages passwords.

## Tests

`./build.sh` runs `meakValidate test meakJar` for each project. The Java tests use in-memory H2. The [optional browser test](Browser/portal.cjs) checks the sign-in flow, customer isolation, mobile layout and live updates in both directions. With the demo running, open a second Bash terminal in the repository root. This test requires Node.js and the original demo password.

```bash
npm install --no-save --package-lock=false playwright
npx playwright install chromium
read -rs -p "Demo password: " DEMO_PASSWORT
echo
DEMO_PASSWORT="$DEMO_PASSWORT" node Browser/portal.cjs
# Stop and restart all three services in the first terminal before continuing.
DEMO_PASSWORT="$DEMO_PASSWORT" node Browser/portal.cjs --after-restart
unset DEMO_PASSWORT
```

## Scope and local data

Use fictional data only. This local demo uses HTTP on localhost, a shared initial password and one instance of each service. The ticket service stores replies as JSON in the ticket row. Ticket numbering assumes tickets are never deleted.

Keep the keys and client secrets in `run/` and the H2 files in `*/data/` private. To reset the demo, stop all services and move those directories out of the project together.
