import java.nio.file.Path;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        try {
            System.out.println("Loading tickets...");
            List<Ticket> loadedTickets = TicketMigration.loadTickets(Path.of("tickets.txt"), Path.of("tickets.json"));

            System.out.println("Tickets loaded: " + loadedTickets.size());

            Repository<Ticket> repository = new Repository<>();

            for (Ticket ticket : loadedTickets) {
                repository.add(ticket);
            }

            System.out.println("\nTotal tickets: " + repository.all().size());

            System.out.println("\nLoaded Tickets:");
            for (Ticket ticket : repository.all()) {
                System.out.println(ticket);
            }

            System.out.println("\nTriage Board:");
            TriageBoard.printTriageBoard(repository.all());

            if (!repository.all().isEmpty()) {
                Ticket firstTicket = repository.all().get(0);

                System.out.println("\nFinding Ticket:");
                System.out.println(repository.findById(firstTicket.getId()));
            }

            System.out.println("\nOldest Ticket:");
            System.out.println(TriageQueue.oldest(repository.all()));

            System.out.println("\nTriage Queue:");
            TriageQueue.serveTickets(repository);

            ReportGenerator.generateReport(
                    repository.all(),
                    "ticket-report.txt"
            );

            System.out.println("\nReport generated.");

        } catch (TicketNotFoundException e) {
            System.out.println("Error: " + e.getMessage());

        } catch (InvalidTicketDataException e) {
            System.out.println("Error: " + e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
