package com.bisp.asiainfo.entity.request;

import com.bisp.asiainfo.entity.PostSchemeWordContent;

import java.util.List;



public class PageResult<T> {
    private List<T> list;
    private long total;

    public PageResult(List<T> list, long total) {
        this.list = list;
        this.total = total;
    }

    // Getters and Setters
    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}

