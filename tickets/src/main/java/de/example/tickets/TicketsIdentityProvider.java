package de.example.tickets;

import dev.meak.auth.idp.ExternalIDPConfig;
import dev.meak.context.Component;

import java.util.Objects;

/** Gleicher IdP-Aussteller wie das Portal. Das Ticketsystem initiiert keinen eigenen Login. */
@Component
class TicketsIdentityProvider implements ExternalIDPConfig {
    @Override public String getIdpId() { return "meak-idp"; }
    @Override public String getIdpServerUrl() { return "http://localhost:18701"; }
    @Override public String getClientId() { return "ticketsystem"; }
    @Override public String getClientSecret() {
        return Objects.requireNonNull(System.getenv("DEMO_CLIENT_SECRET_TICKETS"), "DEMO_CLIENT_SECRET_TICKETS");
    }
}
