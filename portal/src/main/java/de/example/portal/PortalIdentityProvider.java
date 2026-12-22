package de.example.portal;

import dev.meak.auth.idp.ExternalIDPConfig;
import dev.meak.context.Component;

import java.util.Objects;

/** Das Portal ist Client der zentralen Anmeldung (MEAK-IdP auf Port 18701). */
@Component
class PortalIdentityProvider implements ExternalIDPConfig {
    @Override public String getIdpId() { return "meak-idp"; }
    @Override public String getIdpServerUrl() { return "http://localhost:18701"; }
    @Override public String getClientId() { return "kundenportal"; }
    @Override public String getClientSecret() {
        return Objects.requireNonNull(System.getenv("DEMO_CLIENT_SECRET_PORTAL"), "DEMO_CLIENT_SECRET_PORTAL");
    }
}
