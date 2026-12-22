package de.example.portal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoUsersTest {
    private final DemoUsers users = new DemoUsers();

    @Test
    void customerHasNameAndKundenRolle() {
        var account = users.getUserAccount("anna.keller").orElseThrow();
        assertEquals("Anna Keller", account.getName());
        assertTrue(account.getRoles().contains("KUNDE"));
    }

    @Test
    void unknownUserIsEmpty() {
        assertTrue(users.getUserAccount("unbekannt").isEmpty());
    }
}
