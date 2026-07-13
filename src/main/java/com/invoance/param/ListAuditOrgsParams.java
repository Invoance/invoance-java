package com.invoance.param;

/** Parameters for {@code client.audit().orgs().list(...)}. */
public final class ListAuditOrgsParams {
    public final Boolean includeArchived;

    private ListAuditOrgsParams(Builder b) {
        this.includeArchived = b.includeArchived;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Boolean includeArchived;

        public Builder includeArchived(Boolean v) { this.includeArchived = v; return this; }

        public ListAuditOrgsParams build() {
            return new ListAuditOrgsParams(this);
        }
    }
}
