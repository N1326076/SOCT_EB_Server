package com.campus.rajni.dto;

public class EventSearchCriteria {

    private String type;
    private String venue;
    private String keyword;
    private String fromDate;
    private String toDate;

    private Double maxCost;
    private Boolean freeOnly;
    private Boolean availableOnly;
    private Double lat;
    private Double lng;
    private Double radiusKm;
    private String sortBy = "date";
    private String sortDir = "asc";

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }
    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }
    public Double getMaxCost() { return maxCost; }
    public void setMaxCost(Double maxCost) { this.maxCost = maxCost; }
    public Boolean getFreeOnly() { return freeOnly; }
    public void setFreeOnly(Boolean freeOnly) { this.freeOnly = freeOnly; }
    public Boolean getAvailableOnly() { return availableOnly; }
    public void setAvailableOnly(Boolean availableOnly) { this.availableOnly = availableOnly; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
    public Double getRadiusKm() { return radiusKm; }
    public void setRadiusKm(Double radiusKm) { this.radiusKm = radiusKm; }
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    public String getSortDir() { return sortDir; }
    public void setSortDir(String sortDir) { this.sortDir = sortDir; }
}