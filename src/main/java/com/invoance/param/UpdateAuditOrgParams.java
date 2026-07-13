package com.invoance.param;

/** Parameters for {@code client.audit().orgs().update(...)}. */
public final class UpdateAuditOrgParams {
    public final String name;
    public final boolean clearName;

    private UpdateAuditOrgParams(Builder b) {
        this.name = b.name;
        this.clearName = b.clearName;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String name;
        private boolean clearName;

        /** Set a new display name (last call wins over a prior {@code clearName()}). */
        public Builder name(String v) { this.name = v; this.clearName = false; return this; }

        /** Send {@code "name": null} to clear the org's display name (last call wins). */
        public Builder clearName() { this.clearName = true; this.name = null; return this; }

        /**
         * @throws IllegalStateException if neither {@link #name(String)} nor
         *     {@link #clearName()} was called — an update must say what to do.
         */
        public UpdateAuditOrgParams build() {
            if (!clearName && name == null) {
                throw new IllegalStateException(
                    "UpdateAuditOrgParams requires name(...) or clearName()");
            }
            return new UpdateAuditOrgParams(this);
        }
    }
}
