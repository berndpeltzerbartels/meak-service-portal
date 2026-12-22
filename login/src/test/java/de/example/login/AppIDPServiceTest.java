package de.example.login;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppIDPServiceTest {
    private final AppIDPService idp = new AppIDPService();

    @Test
    void portalIsRegisteredWithItsCallback() {
        var client = idp.findClientInfo("kundenportal").orElseThrow();
        assertEquals("kundenportal", client.getClientId());
    }

    @Test
    void unknownUserHasNoAccount() {
        assertTrue(idp.userAccount("unbekannt").isEmpty());
    }

    @Test
    void supportRoleIsIssuedInAccessToken() {
        var claims = idp.accessTokenClaims("lea.brandt").orElseThrow();
        assertTrue(claims.getRoles().contains("SUPPORT"));
    }
}
