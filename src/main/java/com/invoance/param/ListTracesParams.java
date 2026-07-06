package com.invoance.param;

/** Parameters for {@code client.traces().list(...)}. {@code status} ∈ {@code open|sealed}. */
public final class ListTracesParams {
    public final Integer page;
    public final Integer limit;
    public final String status;

    private ListTracesParams(Builder b) {
        this.page = b.page;
        this.limit = b.limit;
        this.status = b.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Integer page;
        private Integer limit;
        private String status;

        public Builder page(Integer v) { this.page = v; return this; }
        public Builder limit(Integer v) { this.limit = v; return this; }
        public Builder status(String v) { this.status = v; return this; }

        public ListTracesParams build() {
            return new ListTracesParams(this);
        }
    }
}
