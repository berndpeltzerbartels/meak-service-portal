package de.example.tickets.ticket;

import dev.meak.ddl.Change;
import dev.meak.ddl.ChangeSet;
import dev.meak.ddl.DDL;

@ChangeSet("tickets")
class TicketSchema {
    @Change("create-tickets")
    void create(DDL ddl) {
        var table = ddl.createTable("tickets");
        table.addColumn("id").varchar(32).primaryKey();
        table.addColumn("betreff").varchar(120).notNull();
        table.addColumn("beschreibung").varchar(4000).notNull();
        table.addColumn("kunden_id").varchar(100).notNull();
        table.addColumn("kunden_name").varchar(150).notNull();
        table.addColumn("status").varchar(40).notNull();
        table.addColumn("erstellt_am").varchar(10).notNull();
        table.addColumn("antworten").varchar(1000000).notNull();
    }
}
