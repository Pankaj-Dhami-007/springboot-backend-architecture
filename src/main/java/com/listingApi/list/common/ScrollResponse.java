package com.listingApi.list.common;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ScrollResponse<T> {

    private List<T> items;
    //help to fetch the next page records
    private String scrollId;// encoded scroll position for next page
    private boolean hasNext;
    private int pageSize;
}
