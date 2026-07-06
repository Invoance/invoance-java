package com.invoance.param;

import java.util.Map;

/** Parameters for {@code client.traces().create(...)}. */
public final class CreateTraceParams {
    public final String label;
    public final Map<String, Object> metadata;

    private CreateTraceParams(Builder b) {
        this.label = b.label;
        this.metadata = b.metadata;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String label;
        private Map<String, Object> metadata;

        public Builder label(String v) { this.label = v; return this; }
        public Builder metadata(Map<String, Object> v) { this.metadata = v; return this; }

        public CreateTraceParams build() {
            return new CreateTraceParams(this);
        }
    }
}
