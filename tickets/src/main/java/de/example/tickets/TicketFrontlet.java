package de.example.tickets;

import de.example.tickets.ticket.Ticket;
import de.example.tickets.ticket.TicketService;
import dev.meak.Action;
import dev.meak.Authenticated;
import dev.meak.Frontlet;
import dev.meak.FormData;
import dev.meak.ModelData;
import dev.meak.RefreshEventPublisher;
import dev.meak.RefreshOnUpdateEvents;
import dev.meak.Roles;
import dev.meak.UserId;
import dev.meak.validation.Mandatory;
import dev.meak.validation.MaxLength;

import java.util.List;

/** Geschuetztes Frontlet: Ticketliste, Anlage (Kunde) und Antwort (Support). */
@Frontlet
@Authenticated
@RefreshOnUpdateEvents("tickets-changed")
class TicketFrontlet {
    private static final String REFRESH_KEY = "tickets-changed";
    private final TicketService tickets;
    private final DemoUsers users;
    private final RefreshEventPublisher publisher;

    TicketFrontlet(TicketService tickets, DemoUsers users, RefreshEventPublisher publisher) {
        this.tickets = tickets;
        this.users = users;
        this.publisher = publisher;
    }

    @ModelData("tickets")
    List<Ticket> tickets(@UserId String userId) {
        return tickets.ticketsFor(userId, isSupport(userId));
    }

    @ModelData("support")
    boolean support(@UserId String userId) {
        return isSupport(userId);
    }

    @ModelData("offeneTickets")
    List<Ticket> offeneTickets(@UserId String userId) {
        return isSupport(userId) ? tickets.offene() : List.of();
    }

    @ModelData("neuesTicket")
    NeuesTicket neuesTicket() {
        return new NeuesTicket();
    }

    @ModelData("antwort")
    AntwortForm antwort() {
        return new AntwortForm();
    }

    @Action
    @Roles("KUNDE")
    void neuesTicket(@FormData("neuesTicket") NeuesTicket form, @UserId String userId) {
        String name = users.getUserAccount(userId).map(a -> a.getName()).orElse(userId);
        tickets.createTicket(userId, name, form.betreff, form.beschreibung);
        for (String supportId : users.supportIds()) {
            publisher.publishToUser(REFRESH_KEY, supportId);
        }
    }

    @Action
    @Roles("SUPPORT")
    void antworten(@FormData("antwort") AntwortForm form, @UserId String userId) {
        String name = users.getUserAccount(userId).map(a -> a.getName()).orElse(userId);
        Ticket ticket = tickets.antworten(form.ticketId, name, form.text);
        // Nur der betroffene Kunde erhaelt das Live-Update.
        publisher.publishToUser(REFRESH_KEY, ticket.getKundenId());
    }

    private boolean isSupport(String userId) {
        return users.getUserAccount(userId).map(a -> a.getRoles().contains("SUPPORT")).orElse(false);
    }

    /** Formularobjekt fuer ein neues Ticket. */
    static class NeuesTicket {
        @Mandatory @MaxLength(120) public String betreff;
        @Mandatory @MaxLength(4000) public String beschreibung;
    }

    /** Formularobjekt fuer eine Support-Antwort. */
    static class AntwortForm {
        @Mandatory public String ticketId;
        @Mandatory @MaxLength(4000) public String text;
    }
}
