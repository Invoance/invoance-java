package com.invoance.param;

/** Parameters for {@code client.audit().portalSessions().create(...)}. */
public final class CreatePortalSessionParams {
    public final String organizationId;
    public final String intent;
    public final Integer sessionDurationSeconds;
    public final Integer linkDurationSeconds;

    private CreatePortalSessionParams(Builder b) {
        this.organizationId = b.organizationId;
        this.intent = b.intent;
        this.sessionDurationSeconds = b.sessionDurationSeconds;
        this.linkDurationSeconds = b.linkDurationSeconds;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String organizationId;
        private String intent;
        private Integer sessionDurationSeconds;
        private Integer linkDurationSeconds;

        public Builder organizationId(String v) { this.organizationId = v; return this; }
        /** {@code audit_logs} or {@code log_streams}. */
        public Builder intent(String v) { this.intent = v; return this; }
        public Builder sessionDurationSeconds(Integer v) { this.sessionDurationSeconds = v; return this; }
        public Builder linkDurationSeconds(Integer v) { this.linkDurationSeconds = v; return this; }

        public CreatePortalSessionParams build() {
            return new CreatePortalSessionParams(this);
        }
    }
}
