package de.example.tickets.ticket;

import dev.meak.context.Component;

import dev.meak.context.AppContextInitializedEvent;
import dev.meak.context.EventListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Component
public class TicketService {
    private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private final TicketRepository tickets;

    TicketService(TicketRepository tickets) {
        this.tickets = tickets;
    }

    public List<Ticket> ticketsFor(String userId, boolean support) {
        return support ? tickets.newestFirst() : tickets.forCustomer(userId);
    }

    public List<Ticket> offene() {
        return tickets.openTickets();
    }

    public synchronized Ticket createTicket(String kundenId, String kundenName, String betreff, String beschreibung) {
        if (betreff == null || betreff.isBlank() || beschreibung == null || beschreibung.isBlank()) {
            throw new IllegalArgumentException("Betreff und Beschreibung sind Pflichtfelder.");
        }
        String id = "T-" + (1001 + tickets.count());
        var ticket = new Ticket(id, betreff.trim(), beschreibung.trim(), kundenId, kundenName,
                "Offen", LocalDate.now().format(DATUM));
        return tickets.save(ticket);
    }

    /** Nur der Support darf aufrufen. Die Pruefung der Rolle erfolgt im Frontlet. */
    public synchronized Ticket antworten(String ticketId, String supportName, String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("Die Antwort darf nicht leer sein.");
        Ticket ticket = find(ticketId).orElseThrow(() -> new IllegalArgumentException("Ticket unbekannt: " + ticketId));
        if ("Geschlossen".equals(ticket.getStatus())) throw new IllegalArgumentException("Ticket geschlossen");
        ticket.addAntwort(new Antwort(supportName, text.trim(), LocalDate.now().format(DATUM)));
        return tickets.save(ticket);
    }

    public Optional<Ticket> find(String ticketId) {
        return tickets.findById(ticketId);
    }

    @EventListener
    void seed(AppContextInitializedEvent event) {
        if (tickets.count() != 0) return;
        tickets.save(new Ticket("T-1001", "Router startet nicht mehr", "Seit dem Update am Montag leuchtet die Störungs-LED dauerhaft rot.",
                "anna.keller", "Anna Keller", "Offen", "18.12.2026"));
        tickets.save(new Ticket("T-1002", "Rechnung Dezember fehlt", "Die Dezember-Rechnung ist im Postfach nicht angekommen.",
                "anna.keller", "Anna Keller", "In Bearbeitung", "19.12.2026"));
        tickets.save(new Ticket("T-1003", "Passwort zurücksetzen", "Ich komme nicht mehr in mein Kundenkonto.",
                "ben.wagner", "Ben Wagner", "Geschlossen", "10.12.2026"));
        tickets.save(new Ticket("T-1004", "Software-Update fehlgeschlagen", "Das Update bricht bei 60 % ab.",
                "ben.wagner", "Ben Wagner", "Offen", "21.12.2026"));
    }
}
