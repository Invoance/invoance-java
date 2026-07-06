import com.invoance.InvoanceClient;
import com.invoance.model.AnchorDocumentResponse;
import com.invoance.param.AnchorFileParams;

/**
 * Anchor a document file: hashes + uploads in one call.
 *
 * <pre>java ... AnchorDocument ./invoice.pdf "Invoice #1042"</pre>
 */
public class AnchorDocument {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("usage: AnchorDocument <path> [documentRef]");
            System.exit(2);
        }
        InvoanceClient client = new InvoanceClient();

        AnchorFileParams.Builder params = AnchorFileParams.builder().file(args[0]);
        if (args.length > 1) {
            params.documentRef(args[1]);
        }

        AnchorDocumentResponse doc = client.documents().anchorFile(params.build());
        System.out.println("event_id=" + doc.eventId);
        System.out.println("document_hash=" + doc.documentHash);
        System.out.println("status=" + doc.status);
    }
}
