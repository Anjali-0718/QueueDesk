import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

public class TicketAnalyticsTest {
    private BugTicket createBugTicket() {
        return new BugTicket(
                "Login issue",
                "Cannot login",
                "Anjali",
                Priority.CRITICAL,
                Severity.HIGH,
                "Check login"
        );
    }

    private FeatureRequestTicket createFeatureTicket() {
        return new FeatureRequestTicket(
                "Dark mode",
                "Add dark mode",
                "Rahul",
                Priority.MEDIUM,
                5,
                "Improve UI"
        );
    }
    @Test
    void countByPriority_returnsCorrectCounts(){
        BugTicket bug1 = createBugTicket();
        BugTicket bug2 = createBugTicket();
        FeatureRequestTicket feature = createFeatureTicket();
        List<Ticket> tickets = List.of(bug1, bug2, feature);
        Map<Priority, Long> result = TicketAnalytics.countByPriority(tickets);
        assertEquals(2L, result.get(Priority.CRITICAL));
        assertEquals(1L, result.get(Priority.MEDIUM));
    }

    @Test
    void groupByAssignee_groupsTicketsCorrectly() {
        BugTicket bug = createBugTicket();
        FeatureRequestTicket feature = createFeatureTicket();
        bug.setAssignee("Anjali");
        feature.setAssignee("Rahul");
        List<Ticket> tickets = List.of(bug, feature);
        Map<String, List<Ticket>> result = TicketAnalytics.groupByAssignee(tickets);

        assertEquals(1, result.get("Anjali").size());
        assertEquals(1, result.get("Rahul").size());
        assertEquals(2, result.size());
    }

    @Test
    void groupByAssignee_ignoresUnassignedTickets() {
        BugTicket bug = createBugTicket();
        FeatureRequestTicket feature = createFeatureTicket();
        bug.setAssignee("Anjali");
        List<Ticket> tickets = List.of(bug, feature);
        Map<String, List<Ticket>> result = TicketAnalytics.groupByAssignee(tickets);

        assertEquals(1, result.size());
        assertTrue(result.containsKey("Anjali"));
        assertFalse(result.containsKey(null));
    }

    @Test
    void averageEffortHours_returnsCorrectAverage() {
        BugTicket bug = createBugTicket();
        FeatureRequestTicket feature = createFeatureTicket();
        List<Ticket> tickets = List.of(bug, feature);
        double expectedAverage = (bug.estimateEffortHours() + feature.estimateEffortHours())/2.0;
        double actualAverage = TicketAnalytics.averageEffortHours(tickets);

        assertEquals(expectedAverage, actualAverage, 0.001);
    }

    @Test
    void averageEffortHours_returnsZeroForEmptyList() {
        List<Ticket> tickets = List.of();
        double result = TicketAnalytics.averageEffortHours(tickets);

        assertEquals(0.0, result, 0.001);
    }

    @Test
    void totalEffortHours_returnsCorrectTotal() {
        BugTicket bug = createBugTicket();
        FeatureRequestTicket feature = createFeatureTicket();
        List<Ticket> tickets = List.of(bug, feature);

        double expectedTotal = bug.estimateEffortHours() + feature.estimateEffortHours();

        double actualTotal = TicketAnalytics.totalEffortHours(tickets);

        assertEquals(expectedTotal, actualTotal, 0.001);
    }

    @Test
    void totalEffortHours_returnsZeroForEmptyList() {
        List<Ticket> tickets = List.of();

        double result = TicketAnalytics.totalEffortHours(tickets);

        assertEquals(0.0, result, 0.001);
    }

    @Test
    void oldestOpenTicket_returnsOldestOpenTicket() {
        BugTicket oldest = createBugTicket();
        BugTicket newer = createBugTicket();
        BugTicket closed = createBugTicket();

        oldest.setStatus(Status.OPEN);
        newer.setStatus(Status.OPEN);
        closed.setStatus(Status.CLOSED);

        List<Ticket> tickets = List.of(oldest, newer, closed);

        Optional<Ticket> result = TicketAnalytics.oldestOpenTicket(tickets);

        assertTrue(result.isPresent());
        assertSame(oldest, result.get());
    }

    @Test
    void oldestOpenTicket_returnsEmptyWhenNoOpenTickets() {
        BugTicket bug = createBugTicket();
        bug.setStatus(Status.CLOSED);

        List<Ticket> tickets = List.of(bug);

        Optional<Ticket> result = TicketAnalytics.oldestOpenTicket(tickets);

        assertTrue(result.isEmpty());
    }

    @Test
    void tagLine_returnsUniqueSortedTags() {
        BugTicket bug = createBugTicket();
        FeatureRequestTicket feature = createFeatureTicket();

        bug.addTag("backend");
        bug.addTag("urgent");

        feature.addTag("frontend");
        feature.addTag("backend");
        List<Ticket> tickets = List.of(bug, feature);

        String result = TicketAnalytics.tagLine(tickets);

        assertEquals("backend, frontend, urgent", result);
    }

    @Test
    void tagLine_returnsEmptyStringForEmptyList() {
        List<Ticket> tickets = List.of();

        String result = TicketAnalytics.tagLine(tickets);

        assertEquals("", result);
    }
}
