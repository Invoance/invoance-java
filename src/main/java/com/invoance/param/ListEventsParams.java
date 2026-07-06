package com.invoance.param;

/** Parameters for {@code client.events().list(...)}. */
public final class ListEventsParams {
    public final Integer page;
    public final Integer limit;
    public final String dateFrom;
    public final String dateTo;
    public final String eventType;

    private ListEventsParams(Builder b) {
        this.page = b.page;
        this.limit = b.limit;
        this.dateFrom = b.dateFrom;
        this.dateTo = b.dateTo;
        this.eventType = b.eventType;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Integer page;
        private Integer limit;
        private String dateFrom;
        private String dateTo;
        private String eventType;

        public Builder page(Integer v) { this.page = v; return this; }
        public Builder limit(Integer v) { this.limit = v; return this; }
        public Builder dateFrom(String v) { this.dateFrom = v; return this; }
        public Builder dateTo(String v) { this.dateTo = v; return this; }
        public Builder eventType(String v) { this.eventType = v; return this; }

        public ListEventsParams build() {
            return new ListEventsParams(this);
        }
    }
}
