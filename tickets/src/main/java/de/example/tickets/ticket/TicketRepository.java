package de.example.tickets.ticket;

import dev.meak.sql.CrudRepository;
import dev.meak.sql.Param;
import dev.meak.sql.Repository;
import dev.meak.sql.Select;
import java.util.List;

@Repository
interface TicketRepository extends CrudRepository<Ticket, String> {
    @Select("SELECT * FROM tickets WHERE kunden_id = {kunde} ORDER BY id DESC")
    List<Ticket> forCustomer(@Param("kunde") String customer);

    @Select("SELECT * FROM tickets ORDER BY id DESC")
    List<Ticket> newestFirst();

    @Select("SELECT * FROM tickets WHERE status <> 'Geschlossen' ORDER BY id DESC")
    List<Ticket> openTickets();
}
