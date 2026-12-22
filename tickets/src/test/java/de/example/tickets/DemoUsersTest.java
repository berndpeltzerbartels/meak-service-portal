package de.example.tickets;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoUsersTest {
    @Test
    void supportRoleIsKnown() {
        assertTrue(new DemoUsers().getUserAccount("lea.brandt").orElseThrow().getRoles().contains("SUPPORT"));
    }
}
