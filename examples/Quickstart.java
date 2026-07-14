import com.invoance.InvoanceClient;
import com.invoance.model.IngestEventResponse;
import com.invoance.model.ValidationResult;
import com.invoance.param.IngestEventParams;

import java.util.Map;

/**
 * Minimal end-to-end quickstart.
 *
 * <pre>
 *   export INVOANCE_API_KEY=invoance_live_...
 *   ./gradlew build
 *   javac -cp "build/libs/invoance-0.2.0.jar" examples/Quickstart.java -d /tmp/ex
 *   java  -cp "/tmp/ex:build/libs/invoance-0.2.0.jar:$(gradle deps...)" Quickstart
 * </pre>
 */
public class Quickstart {
    public static void main(String[] args) {
        InvoanceClient client = new InvoanceClient();

        ValidationResult check = client.validate();
        System.out.println("valid=" + check.isValid()
                + " reason=" + check.getReason()
                + " base=" + check.getBaseUrl());
        if (!check.isValid()) {
            return;
        }

        IngestEventResponse event = client.events().ingest(
                IngestEventParams.builder()
                        .eventType("policy.approval")
                        .payload(Map.of("policy_id", "pol_001", "decision", "approved"))
                        .build());

        System.out.println("event_id=" + event.eventId);
        System.out.println("ingested_at=" + event.ingestedAt);
    }
}
