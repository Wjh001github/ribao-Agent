package com.bisp.asiainfo.entity;

import java.util.Date;

public class OverlapPeriod {
    private Date startDate;
    private Date endDate;

    public OverlapPeriod(Date actualOverlapStartDate, Date actualOverlapEndDate) {
        this.startDate = actualOverlapStartDate;
        this.endDate = actualOverlapEndDate;
    }

    // Getters and Setters
    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
}
