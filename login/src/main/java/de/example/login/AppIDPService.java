package de.example.login;

import dev.meak.auth.AccessTokenClaims;
import dev.meak.auth.IDPClientInfo;
import dev.meak.auth.IDPClientInfoImpl;
import dev.meak.auth.IDPService;
import dev.meak.auth.IDPUserInfo;
import dev.meak.auth.IDPUserInfoImpl;
import dev.meak.auth.IDTokenClaims;
import dev.meak.context.Component;

import de.example.accounts.DemoAccount;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Zentrale Anmeldung (OpenID Connect Provider) fuer Portal und Ticketsystem. */
@Component
class AppIDPService implements IDPService {

    static final String PORTAL_CLIENT = "kundenportal";
    static final String TICKETS_CLIENT = "ticketsystem";

    private final Map<String, IDPClientInfo> clients = Map.of(
            PORTAL_CLIENT, new IDPClientInfoImpl(PORTAL_CLIENT,
                    Set.of("http://localhost:18702/meak/auth/callback/meak-idp")),
            TICKETS_CLIENT, new IDPClientInfoImpl(TICKETS_CLIENT,
                    Set.of("http://localhost:18703/meak/auth/callback/meak-idp")));

    @Override
    public Optional<IDPUserInfo> userAccount(String userId) {
        if (DemoAccount.find(userId).isEmpty()) return Optional.empty();
        return Optional.of(new IDPUserInfoImpl(userId, PORTAL_CLIENT));
    }

    @Override
    public Optional<AccessTokenClaims> accessTokenClaims(String userId) {
        String role = DemoAccount.find(userId).map(DemoAccount::role).orElse(null);
        if (role == null) return Optional.empty();
        var claims = new AccessTokenClaims();
        claims.setUsername(userId);
        claims.setRoles(List.of(role));
        return Optional.of(claims);
    }

    @Override
    public Optional<IDTokenClaims> idTokenClaims(String userId) {
        if (DemoAccount.find(userId).isEmpty()) return Optional.empty();
        var claims = new IDTokenClaims();
        claims.setPreferredUsername(userId);
        return Optional.of(claims);
    }

    @Override
    public Optional<IDPClientInfo> findClientInfo(String clientId) {
        return Optional.ofNullable(clients.get(clientId));
    }
}
