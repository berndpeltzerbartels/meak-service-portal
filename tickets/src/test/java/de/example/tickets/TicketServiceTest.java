package de.example.tickets;

import de.example.tickets.ticket.TicketService;
import dev.meak.boot.test.MeakTest;
import dev.meak.context.IntegrationTestContext;
import dev.meak.distributed.MeakDistributedConfig;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MeakTest(value = TicketServiceTest.LocalOnly.class, packageClasses = TicketService.class)
class TicketServiceTest {
    static class LocalOnly implements MeakDistributedConfig {
        @Override public List<String> getHosts() { return List.of(); }
    }

    private TicketService service;

    @BeforeEach
    void connect(IntegrationTestContext context) {
        service = context.getSingleton(TicketService.class);
    }

    @Test
    void supportSelectorIsEmptyInCustomerModels() {
        var frontlet = new TicketFrontlet(service, new DemoUsers(), null);
        assertTrue(frontlet.offeneTickets("anna.keller").isEmpty());
        assertTrue(frontlet.offeneTickets("ben.wagner").isEmpty());
        assertFalse(frontlet.offeneTickets("lea.brandt").isEmpty());
    }

    @Test
    void closedTicketCannotReceiveReplies() {
        assertThrows(IllegalArgumentException.class, () -> service.antworten("T-1003", "Lea Brandt", "Hallo"));
    }

    @Test
    void customerSeesOnlyOwnTickets() {
        var tickets = service.ticketsFor("anna.keller", false);
        assertEquals(2, tickets.size());
        assertTrue(tickets.stream().allMatch(t -> t.getKundenId().equals("anna.keller")));
    }

    @Test
    void supportSeesAllTickets() {
        assertTrue(4 <= service.ticketsFor("lea.brandt", true).size());
    }

    @Test
    void ticketAndReplyRoundTripThroughSql() {
        var created = service.createTicket("ben.wagner", "Ben Wagner", "Neues Anliegen", "Details zum Anliegen");
        service.antworten(created.getId(), "Lea Brandt", "Wir kümmern uns darum.");

        var reloaded = service.find(created.getId()).orElseThrow();
        assertEquals("Neues Anliegen", reloaded.getBetreff());
        assertEquals(1, reloaded.getAntworten().size());
        assertEquals("Wir kümmern uns darum.", reloaded.getAntworten().get(0).getText());
    }

    @Test
    void emptyBetreffIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createTicket("anna.keller", "Anna Keller", " ", "Text"));
    }

    @Test
    void emptyReplyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.antworten("T-1001", "Lea Brandt", ""));
    }
}
