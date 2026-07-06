package com.invoance.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class ListTracesResponse {
    @JsonProperty("traces") public List<TraceListItem> traces;
    @JsonProperty("page") public int page;
    @JsonProperty("limit") public int limit;
    @JsonProperty("total") public long total;
    @JsonProperty("has_more") public boolean hasMore;
}
