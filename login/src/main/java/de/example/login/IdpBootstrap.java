package de.example.login;

import de.example.accounts.DemoAccount;
import dev.meak.auth.IDPCredentialRepository;
import dev.meak.auth.IDPCredentialService;
import dev.meak.context.AppContextInitializedEvent;
import dev.meak.context.Component;
import dev.meak.context.EventListener;

/**
 * Legt beim ersten Start Passwoerter der Demo-Konten und Client-Secrets an.
 * Quellen: DEMO_PASSWORT, DEMO_CLIENT_SECRET_PORTAL, DEMO_CLIENT_SECRET_TICKETS.
 * Vorhandene Eintraege bleiben beim Neustart unveraendert.
 */
@Component
class IdpBootstrap {
    private final IDPCredentialRepository records;
    private final IDPCredentialService credentials;

    IdpBootstrap(IDPCredentialRepository records, IDPCredentialService credentials) {
        this.records = records;
        this.credentials = credentials;
    }

    @EventListener
    void provision(AppContextInitializedEvent event) {
        for (DemoAccount account : DemoAccount.ALL) {
            String userId = account.id();
            if (records.findUserById(userId).isEmpty()) {
                credentials.setUserPassword(userId, required("DEMO_PASSWORT"));
            }
        }
        provisionClient(AppIDPService.PORTAL_CLIENT, required("DEMO_CLIENT_SECRET_PORTAL"));
        provisionClient(AppIDPService.TICKETS_CLIENT, required("DEMO_CLIENT_SECRET_TICKETS"));
    }

    private void provisionClient(String clientId, String secret) {
        if (records.findClientById(clientId).isEmpty()) {
            credentials.setClientSecret(clientId, secret);
        }
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException(name + " fehlt (siehe README).");
        return value;
    }
}
