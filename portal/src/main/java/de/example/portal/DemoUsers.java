package de.example.portal;

import dev.meak.auth.UserAccountImpl;
import dev.meak.auth.UserAccountService;
import dev.meak.context.Component;

import de.example.accounts.DemoAccount;
import java.util.Optional;
import java.util.Set;

/** Fiktive Demo-Konten. Alle Anwendungen kennen dieselben Benutzer-IDs und Rollen. */
@Component
class DemoUsers implements UserAccountService<UserAccountImpl> {

    private static UserAccountImpl account(String id, String name, String role) {
        var user = new UserAccountImpl();
        String[] parts = name.split(" ", 2);
        user.setUserId(id);
        user.setName(name);
        user.setGivenName(parts[0]);
        user.setFamilyName(parts.length == 2 ? parts[1] : "");
        user.setPreferredUsername(id);
        user.setRoles(Set.of(role));
        return user;
    }

    @Override
    public Optional<UserAccountImpl> getUserAccount(String userId) {
        return DemoAccount.find(userId).map(a -> account(a.id(), a.name(), a.role()));
    }

    @Override
    public void saveUserAccount(UserAccountImpl userAccount) {
        // Konten stammen vom zentralen IdP. Beim Login wird nichts lokal gespeichert.
    }
}
