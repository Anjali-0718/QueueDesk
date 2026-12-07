
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TicketMigration {

    public static List<Ticket> loadTickets(
            Path oldFile,
            Path jsonFile
    ) throws InvalidTicketDataException {

        if (Files.exists(jsonFile)) {
            try {
                return TicketJsonStore.load(jsonFile);

            } catch (InvalidTicketDataException e) {
                System.out.println(
                        "Existing JSON could not be loaded. "
                                + "Loading from tickets.txt instead."
                );
            }
        }

        List<Ticket> tickets = TicketFileLoader.load(oldFile);

        TicketJsonStore.save(tickets, jsonFile);

        return tickets;
    }
}
