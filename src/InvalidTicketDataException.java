public class InvalidTicketDataException extends Exception{

    public InvalidTicketDataException(int lineNumber, String message) {
        super("Invalid ticket data at line " + lineNumber + ": " + message);
    }

    public InvalidTicketDataException(String message, Throwable cause){
        super(message, cause);
    }
}