package de.example.tickets.ticket;

import dev.meak.sql.Entity;
import dev.meak.sql.JsonColumn;
import java.util.ArrayList;
import java.util.List;

/** Support-Ticket mit Betreff, Beschreibung und Antworten. */
@Entity("tickets")
public class Ticket {
    String id;
    String betreff;
    String beschreibung;
    String kundenId;
    String kundenName;
    String status;
    String erstelltAm;
    @JsonColumn List<Antwort> antworten = new ArrayList<>();

    Ticket() {}

    Ticket(String id, String betreff, String beschreibung, String kundenId,
                  String kundenName, String status, String erstelltAm) {
        this.id = id;
        this.betreff = betreff;
        this.beschreibung = beschreibung;
        this.kundenId = kundenId;
        this.kundenName = kundenName;
        this.status = status;
        this.erstelltAm = erstelltAm;
    }

    public String getId() { return id; }
    public String getBetreff() { return betreff; }
    public String getBeschreibung() { return beschreibung; }
    public String getKundenId() { return kundenId; }
    public String getKundenName() { return kundenName; }
    public String getStatus() { return status; }
    public String getErstelltAm() { return erstelltAm; }
    public List<Antwort> getAntworten() { return List.copyOf(antworten); }

    void addAntwort(Antwort antwort) { antworten.add(antwort); status = "In Bearbeitung"; }
}
