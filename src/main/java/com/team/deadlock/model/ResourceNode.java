package com.team.deadlock.model;

public class ResourceNode {
    private final String id;
    private final int totalInstances;
    private int availableInstances;

    public ResourceNode(String id, int totalInstances) {
        this.id = id;
        this.totalInstances = totalInstances;
        this.availableInstances = totalInstances;
    }

    public String getId() {
        return id;
    }

    public int getAvailableInstances() {
        return availableInstances;
    }

    public boolean allocate() {
        if (availableInstances <= 0) return false;
        availableInstances--;
        return true;
    }

    public void release() {
        if (availableInstances < totalInstances) {
            availableInstances++;
        }
    }
}