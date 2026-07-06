import com.invoance.InvoanceClient;
import com.invoance.model.SignatureVerificationResult;

/**
 * Fetch an attestation and verify its Ed25519 signature entirely client-side.
 *
 * <pre>java ... VerifyAttestationSignature &lt;attestation_id&gt;</pre>
 */
public class VerifyAttestationSignature {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("usage: VerifyAttestationSignature <attestation_id>");
            System.exit(2);
        }
        InvoanceClient client = new InvoanceClient();

        SignatureVerificationResult result = client.attestations().verifySignature(args[0]);
        System.out.println("valid=" + result.isValid());
        System.out.println("reason=" + result.getReason());
        System.out.println("signed_data=" + result.getSignedData());
    }
}
