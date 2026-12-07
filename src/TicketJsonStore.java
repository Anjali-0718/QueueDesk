import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import com.fasterxml.jackson.core.type.TypeReference;

public class TicketJsonStore {
    private static final ObjectMapper MAPPER=new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void save(List<Ticket> tickets, Path file) throws InvalidTicketDataException{
        try{ MAPPER.writeValue(file.toFile(),tickets);
        } catch(IOException e){
            throw new InvalidTicketDataException("Failed to save tickets", e);
        }
    }
    public static List<Ticket> load(Path file) throws InvalidTicketDataException{
        try{
            return MAPPER.readValue(file.toFile(), new TypeReference<List<Ticket>>() {});
        } catch (IOException e){
            throw new InvalidTicketDataException("Failed to load tickets",e);
        }
    }
}
