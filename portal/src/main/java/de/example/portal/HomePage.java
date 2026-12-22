package de.example.portal;

import dev.meak.Authenticated;
import dev.meak.ModelData;
import dev.meak.Page;
import dev.meak.UserId;
import dev.meak.WelcomePage;

/** Persoenliche Startseite. Das Ticket-Frontlet kommt vom Ticketsystem (eigener Prozess). */
@WelcomePage
@Page("/index.html")
@Authenticated
class HomePage {
    private final DemoUsers users;

    HomePage(DemoUsers users) {
        this.users = users;
    }

    @ModelData("name")
    String name(@UserId String userId) {
        return users.getUserAccount(userId).map(a -> a.getName()).orElse(userId);
    }

    @ModelData("role")
    String role(@UserId String userId) {
        return users.getUserAccount(userId)
                .map(a -> a.getRoles().contains("SUPPORT") ? "Support" : "Kundenkonto")
                .orElse("");
    }
}
