package com.team.deadlock.model;

import java.util.*;

public class SystemState {
    private final List<ProcessNode> processes = new ArrayList<>();
    private final List<ResourceNode> resources = new ArrayList<>();
    private final Map<ProcessNode, Set<ResourceNode>> requests = new HashMap<>();
    private final Map<ResourceNode, ProcessNode> allocations = new HashMap<>();

    public void addProcess(ProcessNode p) {
        processes.add(p);
        requests.putIfAbsent(p, new HashSet<>());
    }

    public void addResource(ResourceNode r) {
        resources.add(r);
    }

    public void removeProcess(ProcessNode p) {
        // Release all resources held by this process
        List<ResourceNode> heldResources = new ArrayList<>();
        for (Map.Entry<ResourceNode, ProcessNode> e : allocations.entrySet()) {
            if (e.getValue().equals(p)) {
                heldResources.add(e.getKey());
                e.getKey().release();
            }
        }
        
        // Remove allocations
        heldResources.forEach(allocations::remove);
        
        // Remove this process's requests
        requests.remove(p);
        
        // Remove this process from the process list
        processes.remove(p);
    }

    public void requestResource(ProcessNode p, ResourceNode r) {
        Set<ResourceNode> requested = requests.computeIfAbsent(p, k -> new HashSet<>());
        requested.add(r);
    }

    public boolean assignResource(ResourceNode r, ProcessNode p) {
        boolean ok = r.allocate();
        if (ok) {
            allocations.put(r, p);
        }
        return ok;
    }

    public List<ProcessNode> getProcesses() { 
        return processes; 
    }
    
    public List<ResourceNode> getResources() { 
        return resources; 
    }
    
    public Map<ProcessNode, Set<ResourceNode>> getRequests() { 
        return requests; 
    }
    
    public Map<ResourceNode, ProcessNode> getAllocations() { 
        return allocations; 
    }
}