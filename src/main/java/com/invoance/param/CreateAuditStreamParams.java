package com.invoance.param;

/** Parameters for {@code client.audit().streams().create(...)}. v1 supports {@code webhook} only. */
public final class CreateAuditStreamParams {
    public final String url;
    public final String type;

    private CreateAuditStreamParams(Builder b) {
        this.url = b.url;
        this.type = b.type;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String url;
        private String type;

        public Builder url(String v) { this.url = v; return this; }
        public Builder type(String v) { this.type = v; return this; }

        public CreateAuditStreamParams build() {
            return new CreateAuditStreamParams(this);
        }
    }
}
