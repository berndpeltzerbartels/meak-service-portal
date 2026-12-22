# Kundenportal mit verteilter Oberfläche und zentraler Anmeldung

Eine Kundin eröffnet ein Ticket. Der Support sieht es sofort in einem zweiten Browser und antwortet. Die Antwort erscheint direkt in der geöffneten Kundenansicht. Ein anderer Kunde sieht nur seine eigenen Anfragen.

**Eine Anwendung aus drei laufenden Prozessen.** Dieses Repository enthält alle drei Gradle-Projekte für [MEAK 0.5.1](https://meak.dev/). Zum Ausprobieren das ganze Repository klonen und über das Portal einsteigen.

![Annas Kundenportal mit Antwort des Supports im eingebetteten Ticket-Frontlet](docs/anna.png)

## Was läuft wo?

```mermaid
flowchart LR
    B["Browser"]
    P["portal · 18702<br/>Seite und Navigation"]
    I["login · 18701<br/>MEAK Identity Provider"]
    T["tickets · 18703<br/>Frontlet und Daten"]
    B -->|"1 · Portal öffnen"| P
    B -->|"2 · Anmelden"| I
    I -->|"3 · OIDC-Rückleitung über Browser"| P
    B <-->|"4 · Tickets, Aktionen und SSE"| T
```

| Projekt | Was es zeigt | Wo der Code steht |
| --- | --- | --- |
| [portal](portal) | Die geschützte Seite enthält einen Frontlet-Container. Sie braucht keine Java-Abhängigkeit zum Ticketdienst. | [HomePage.html](portal/src/main/java/de/example/portal/HomePage.html), [Host-Konfiguration](portal/src/main/resources/application.properties), [OIDC-Client](portal/src/main/java/de/example/portal/PortalIdentityProvider.java) |
| [login](login) | MEAK als eigener OpenID Connect Identity Provider mit registrierten Clients, Callback-URLs, Benutzerkonten und SQL-Zugangsdaten. | [AppIDPService](login/src/main/java/de/example/login/AppIDPService.java), [IdpBootstrap](login/src/main/java/de/example/login/IdpBootstrap.java), [Anmeldeformular](login/src/main/resources/dev/meak/auth/idp-login.html) |
| [tickets](tickets) | Das entfernte Frontlet liefert Formulare und Liste. Der Server prüft Rollen, filtert nach Kunden-ID und benachrichtigt gezielt per `publishToUser`. | [TicketFrontlet](tickets/src/main/java/de/example/tickets/TicketFrontlet.java), [Template](tickets/src/main/java/de/example/tickets/TicketFrontlet.html), [Repository](tickets/src/main/java/de/example/tickets/ticket/TicketRepository.java), [Schema](tickets/src/main/java/de/example/tickets/ticket/TicketSchema.java) |

Das Portal startet die Anmeldung. Der IdP hat einen eigenen Signaturschlüssel. Nur Portal und Ticketdienst teilen sich den Schlüssel für die MEAK-Anmeldung. Im Netzwerk-Tab des Browsers sieht man die Aufrufe des Frontlets auf Port 18703, während die Adresse der Seite auf Port 18702 bleibt.

## Lokal starten

Du brauchst JDK 21 mit `keytool`, Bash, curl und OpenSSL. Die Ports 18701 bis 18703 müssen frei sein. Die Gradle-Wrapper laden beim ersten Build die benötigten Dateien herunter.

```bash
git clone https://github.com/berndpeltzerbartels/meak-service-portal.git
cd meak-service-portal
./build.sh
./start.sh
```

Beim ersten Start ein neues, nur für diese Demo verwendetes Passwort für die drei Testkonten eingeben. Öffne [das Kundenportal](http://localhost:18702/index.html) und verwende für jedes Konto ein eigenes Browserprofil. Zwei Tabs desselben Profils teilen sich die Anmeldung.

1. Als **anna.keller** ein Ticket mit Betreff und Beschreibung eröffnen.
2. Als **lea.brandt** das Ticket im Support auswählen und antworten. Annas Seite dabei offen lassen.
3. Als **ben.wagner** prüfen, dass Annas Ticket fehlt. Die Daten werden bereits beim Laden gefiltert.

| Zentrale Anmeldung | Ansicht des Supports |
| --- | --- |
| [![Anmeldeseite des separaten IdP](docs/login.png)](docs/login.png) | [![Lea sieht Tickets beider Kunden und kann antworten](docs/support.png)](docs/support.png) |

Strg+C stoppt alle drei Prozesse. Beim nächsten Start bleiben Tickets, Antworten und Zugangsdaten erhalten.

## Ein weiteres Demokonto anlegen

In [DemoAccount.java](accounts/src/main/java/de/example/accounts/DemoAccount.java) einen Eintrag in `ALL` ergänzen, etwa `new DemoAccount("mira.koch", "Mira Koch", "KUNDE")`. Mögliche Rollen sind `KUNDE` und `SUPPORT`. Alle drei Projekte kompilieren dieselbe Liste. `accounts` ist kein vierter Dienst.

Nach dem Stoppen erneut `./build.sh` ausführen. Für das neue Konto beim nächsten Start ein Passwort übergeben. Vorhandene Passwörter bleiben unverändert.

```bash
read -rs -p "Passwort für das neue Konto: " DEMO_PASSWORT
echo
DEMO_PASSWORT="$DEMO_PASSWORT" ./start.sh
unset DEMO_PASSWORT
```

Die Demo hat keine öffentliche Registrierung. Die Rollen stammen aus der gemeinsamen Konfiguration. Die Passwörter verwaltet ausschließlich der IdP.

## Tests und Grenzen

`./build.sh` führt pro Projekt `meakValidate test meakJar` aus. Die Tests verwenden H2 im Speicher. Der [optionale Browsertest](Browser/portal.cjs) prüft den echten Login, die getrennten Kundendaten, die mobile Darstellung und beide Live-Updates. Bei laufender Demo in einem zweiten Bash-Terminal mit Node.js ausführen.

```bash
npm install --no-save --package-lock=false playwright
npx playwright install chromium
read -rs -p "Demopasswort: " DEMO_PASSWORT
echo
DEMO_PASSWORT="$DEMO_PASSWORT" node Browser/portal.cjs
# Jetzt alle drei Dienste im ersten Terminal stoppen und erneut starten.
DEMO_PASSWORT="$DEMO_PASSWORT" node Browser/portal.cjs --after-restart
unset DEMO_PASSWORT
```

Nur für die lokale Entwicklung mit fiktiven Daten. Die Demo verwendet HTTP auf localhost, ein gemeinsames Startpasswort und pro Dienst eine Instanz. Der Ticketdienst speichert Antworten als JSON im Ticket. Die Nummerierung setzt voraus, dass Tickets nicht gelöscht werden. Die Schlüssel und Client-Secrets unter `run/` sowie die H2-Dateien unter `*/data/` privat halten. Für einen vollständigen Neustart mit leeren Daten diese Verzeichnisse bei gestoppten Diensten gemeinsam aus dem Projekt verschieben.
