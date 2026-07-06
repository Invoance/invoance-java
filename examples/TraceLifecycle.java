import com.invoance.InvoanceClient;
import com.invoance.model.CreateTraceResponse;
import com.invoance.model.SealTraceResponse;
import com.invoance.param.CreateTraceParams;
import com.invoance.param.IngestEventParams;

import java.util.Map;

/**
 * Create a trace, attach an event to it, then seal it.
 */
public class TraceLifecycle {
    public static void main(String[] args) {
        InvoanceClient client = new InvoanceClient();

        CreateTraceResponse trace = client.traces().create(
                CreateTraceParams.builder()
                        .label("onboarding-run")
                        .metadata(Map.of("customer", "acme"))
                        .build());
        System.out.println("trace_id=" + trace.traceId + " status=" + trace.status);

        client.events().ingest(
                IngestEventParams.builder()
                        .eventType("onboarding.step")
                        .payload(Map.of("step", "kyc"))
                        .traceId(trace.traceId)
                        .build());

        SealTraceResponse sealed = client.traces().seal(trace.traceId);
        System.out.println("seal status=" + sealed.status + " message=" + sealed.message);
    }
}
