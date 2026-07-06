import com.invoance.AuditVerify;
import com.invoance.InvoanceClient;
import com.invoance.model.AuditVerifyResult;
import com.invoance.param.IngestAuditEventParams;

import java.util.List;
import java.util.Map;

/**
 * Append an audit-log event, then verify its signature offline.
 *
 * <pre>java ... AuditIngestAndVerify &lt;organization_id&gt;</pre>
 */
public class AuditIngestAndVerify {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("usage: AuditIngestAndVerify <organization_id>");
            System.exit(2);
        }
        InvoanceClient client = new InvoanceClient();

        Map<String, Object> ingested = client.audit().events().ingest(
                IngestAuditEventParams.builder()
                        .organizationId(args[0])
                        .action("user.login")
                        .actor(Map.of("type", "user", "id", "u_42"))
                        .targets(List.of(Map.of("type", "document", "id", "doc_9")))
                        .context(Map.of("ip", "10.0.0.1"))
                        .build());

        System.out.println("ingested=" + ingested);

        // Offline verification against the key embedded in the event.
        AuditVerifyResult result = AuditVerify.verifyAuditEvent(ingested);
        System.out.println("valid=" + result.isValid()
                + " reason=" + result.getReason()
                + " keySource=" + result.getKeySource());
    }
}
