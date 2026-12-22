package de.example.accounts;

import java.util.List;
import java.util.Optional;

/** Gemeinsame Demo-Konfiguration. Passwörter kennt nur der IdP. */
public record DemoAccount(String id, String name, String role) {
    public static final List<DemoAccount> ALL = List.of(
            new DemoAccount("anna.keller", "Anna Keller", "KUNDE"),
            new DemoAccount("ben.wagner", "Ben Wagner", "KUNDE"),
            new DemoAccount("lea.brandt", "Lea Brandt", "SUPPORT"));

    public static Optional<DemoAccount> find(String id) {
        return ALL.stream().filter(account -> account.id().equals(id)).findFirst();
    }
}
