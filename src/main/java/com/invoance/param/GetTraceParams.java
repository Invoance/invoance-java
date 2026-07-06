package com.invoance.param;

/** Parameters for {@code client.traces().get(...)} — event pagination. */
public final class GetTraceParams {
    public final Integer eventPage;
    public final Integer eventLimit;

    private GetTraceParams(Builder b) {
        this.eventPage = b.eventPage;
        this.eventLimit = b.eventLimit;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Integer eventPage;
        private Integer eventLimit;

        /** Page number for events (1-based, default 1). Wire key {@code event_page}. */
        public Builder eventPage(Integer v) { this.eventPage = v; return this; }
        /** Max events per page (default 50, max 200). Wire key {@code event_limit}. */
        public Builder eventLimit(Integer v) { this.eventLimit = v; return this; }

        public GetTraceParams build() {
            return new GetTraceParams(this);
        }
    }
}
