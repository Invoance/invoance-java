package com.invoance.param;

/** Parameters for {@code client.attestations().list(...)}. */
public final class ListAttestationsParams {
    public final Integer page;
    public final Integer limit;
    public final String dateFrom;
    public final String dateTo;
    public final String attestationType;
    public final String modelProvider;

    private ListAttestationsParams(Builder b) {
        this.page = b.page;
        this.limit = b.limit;
        this.dateFrom = b.dateFrom;
        this.dateTo = b.dateTo;
        this.attestationType = b.attestationType;
        this.modelProvider = b.modelProvider;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Integer page;
        private Integer limit;
        private String dateFrom;
        private String dateTo;
        private String attestationType;
        private String modelProvider;

        public Builder page(Integer v) { this.page = v; return this; }
        public Builder limit(Integer v) { this.limit = v; return this; }
        public Builder dateFrom(String v) { this.dateFrom = v; return this; }
        public Builder dateTo(String v) { this.dateTo = v; return this; }
        public Builder attestationType(String v) { this.attestationType = v; return this; }
        public Builder modelProvider(String v) { this.modelProvider = v; return this; }

        public ListAttestationsParams build() {
            return new ListAttestationsParams(this);
        }
    }
}
