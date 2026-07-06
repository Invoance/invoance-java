package com.invoance.param;

/** Parameters for {@code client.audit().events().list(...)}. */
public final class ListAuditEventsParams {
    public final String organizationId;
    public final String actions;
    public final String actorId;
    public final String targetId;
    public final String rangeStart;
    public final String rangeEnd;
    public final Integer limit;
    public final String cursor;

    private ListAuditEventsParams(Builder b) {
        this.organizationId = b.organizationId;
        this.actions = b.actions;
        this.actorId = b.actorId;
        this.targetId = b.targetId;
        this.rangeStart = b.rangeStart;
        this.rangeEnd = b.rangeEnd;
        this.limit = b.limit;
        this.cursor = b.cursor;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String organizationId;
        private String actions;
        private String actorId;
        private String targetId;
        private String rangeStart;
        private String rangeEnd;
        private Integer limit;
        private String cursor;

        public Builder organizationId(String v) { this.organizationId = v; return this; }
        public Builder actions(String v) { this.actions = v; return this; }
        public Builder actorId(String v) { this.actorId = v; return this; }
        public Builder targetId(String v) { this.targetId = v; return this; }
        public Builder rangeStart(String v) { this.rangeStart = v; return this; }
        public Builder rangeEnd(String v) { this.rangeEnd = v; return this; }
        public Builder limit(Integer v) { this.limit = v; return this; }
        public Builder cursor(String v) { this.cursor = v; return this; }

        public ListAuditEventsParams build() {
            return new ListAuditEventsParams(this);
        }
    }
}
