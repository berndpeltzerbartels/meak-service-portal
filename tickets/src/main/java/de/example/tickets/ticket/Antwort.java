package de.example.tickets.ticket;

/** Support-Antwort zu einem Ticket. */
public class Antwort {
    private final String autor;
    private final String text;
    private final String datum;

    Antwort(String autor, String text, String datum) {
        this.autor = autor;
        this.text = text;
        this.datum = datum;
    }

    public String getAutor() { return autor; }
    public String getText() { return text; }
    public String getDatum() { return datum; }
}
