package com.team.deadlock.algorithm;

import com.team.deadlock.model.ProcessNode;
import com.team.deadlock.model.ResourceNode;
import com.team.deadlock.model.SystemState;

import java.util.*;

public class DeadlockDetector {
    /**
     * Detects if there is a deadlock cycle using DFS.
     * A cycle occurs when: P1 -> R1 -> P2 -> R2 -> P1 
     * (process waits for resource, resource held by another process)
     */
    public static List<ProcessNode> detectCycle(SystemState state) {
        Map<ProcessNode, Set<ResourceNode>> requests = state.getRequests();
        Map<ResourceNode, ProcessNode> allocations = state.getAllocations();
        
        Set<ProcessNode> visited = new HashSet<>();
        Set<ProcessNode> recursionStack = new HashSet<>();
        List<ProcessNode> cycle = new ArrayList<>();

        for (ProcessNode process : state.getProcesses()) {
            if (!visited.contains(process)) {
                if (dfs(process, requests, allocations, visited, recursionStack, cycle)) {
                    return cycle;
                }
            }
        }

        return Collections.emptyList();
    }

    private static boolean dfs(ProcessNode current,
                               Map<ProcessNode, Set<ResourceNode>> requests,
                               Map<ResourceNode, ProcessNode> allocations,
                               Set<ProcessNode> visited,
                               Set<ProcessNode> recursionStack,
                               List<ProcessNode> cycle) {
        visited.add(current);
        recursionStack.add(current);
        cycle.add(current);

        Set<ResourceNode> requestedResources = requests.getOrDefault(current, new HashSet<>());

        for (ResourceNode resource : requestedResources) {
            // Only consider resources that are NOT held by current process
            ProcessNode holder = allocations.get(resource);

            // If resource is free (not allocated), no cycle through this resource
            if (holder == null) {
                continue;
            }

            // If the holder IS the current process, skip (can't create cycle with itself)
            if (holder.equals(current)) {
                continue;
            }

            if (!visited.contains(holder)) {
                if (dfs(holder, requests, allocations, visited, recursionStack, cycle)) {
                    return true;
                }
            } else if (recursionStack.contains(holder)) {
                // Found a cycle!
                int cycleStart = cycle.indexOf(holder);
                cycle.subList(0, cycleStart).clear();
                return true;
            }
        }

        recursionStack.remove(current);
        cycle.remove(current);
        return false;
    }
}