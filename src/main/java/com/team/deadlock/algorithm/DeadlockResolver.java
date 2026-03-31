package com.team.deadlock.algorithm;

import com.team.deadlock.model.ProcessNode;
import com.team.deadlock.model.SystemState;

import java.util.List;

public class DeadlockResolver {
    /**
     * Selects a victim process from the deadlocked processes.
     * This victim will be terminated to break the deadlock cycle.
     */
    public static ProcessNode selectVictim(List<ProcessNode> deadlockedProcesses) {
        // TODO: Implement victim selection logic (e.g., least resources, shortest job)
        // For now, select the first process
        return deadlockedProcesses.isEmpty() ? null : deadlockedProcesses.getFirst();
    }

    /**
     * Recovers the system by terminating the victim process
     * and releasing all its resources.
     */
    public static void recover(SystemState state, ProcessNode victim) {
        if (victim != null) {
            state.removeProcess(victim);
        }
    }
}