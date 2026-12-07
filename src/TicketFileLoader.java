
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TicketFileLoader {

    public static List<Ticket> load(Path file)
            throws InvalidTicketDataException {

        List<Ticket> tickets = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file.toFile()))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] fields = line.split("\\|", -1);

                String type = fields[0].trim().toLowerCase();

                try {
                    Ticket ticket;

                    switch (type) {

                        case "bug":
                            if (fields.length != 7) {
                                throw new IllegalArgumentException();
                            }

                            ticket = new BugTicket(
                                    fields[1].trim(),
                                    fields[2].trim(),
                                    fields[3].trim(),
                                    Priority.valueOf(
                                            fields[4].trim().toUpperCase()),
                                    Severity.valueOf(
                                            fields[5].trim().toUpperCase()),
                                    fields[6].trim()
                            );
                            break;

                        case "feature":
                            if (fields.length != 7) {
                                throw new IllegalArgumentException();
                            }

                            ticket = new FeatureRequestTicket(
                                    fields[1].trim(),
                                    fields[2].trim(),
                                    fields[3].trim(),
                                    Priority.valueOf(
                                            fields[4].trim().toUpperCase()),
                                    Integer.parseInt(fields[5].trim()),
                                    fields[6].trim()
                            );
                            break;

                        case "access":
                            if (fields.length != 7) {
                                throw new IllegalArgumentException();
                            }

                            ticket = new AccessRequestTicket(
                                    fields[1].trim(),
                                    fields[2].trim(),
                                    fields[3].trim(),
                                    Priority.valueOf(
                                            fields[4].trim().toUpperCase()),
                                    fields[5].trim(),
                                    fields[6].trim()
                            );
                            break;

                        default:
                            throw new IllegalArgumentException();
                    }

                    tickets.add(ticket);

                } catch (Exception e) {
                    throw new InvalidTicketDataException(
                            lineNumber,
                            "Invalid ticket data or incorrect fields for type: "
                                    + type
                    );
                }
            }

        } catch (IOException e) {
            throw new InvalidTicketDataException(
                    0,
                    "Could not read file"
            );
        }

        return tickets;
    }
}
