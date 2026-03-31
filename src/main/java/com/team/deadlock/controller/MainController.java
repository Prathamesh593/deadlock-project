package com.team.deadlock.controller;

import com.team.deadlock.algorithm.DeadlockDetector;
import com.team.deadlock.algorithm.DeadlockResolver;
import com.team.deadlock.model.ProcessNode;
import com.team.deadlock.model.ResourceNode;
import com.team.deadlock.model.SystemState;
import com.team.deadlock.view.GraphVisualizer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;

public class MainController {

    @FXML private Canvas graphCanvas;
    @FXML private TextField processIdInput;
    @FXML private TextField resourceIdInput;
    @FXML private TextField requestProcessInput;
    @FXML private TextField requestResourceInput;
    @FXML private Label statusLabel;

    private SystemState state;
    private GraphVisualizer visualizer;

    @FXML
    public void initialize() {
        state = new SystemState();
        visualizer = new GraphVisualizer(graphCanvas);
        updateUI();
    }

    @FXML
    public void handleAddProcess() {
        String id = processIdInput.getText().trim();
        if (id.isEmpty()) {
            statusLabel.setText("Enter a Process ID");
            return;
        }
        state.addProcess(new ProcessNode(id));
        statusLabel.setText("✓ Added process " + id);
        updateUI();
        processIdInput.clear();
    }

    @FXML
    public void handleAddResource() {
        String id = resourceIdInput.getText().trim();
        if (id.isEmpty()) {
            statusLabel.setText("Enter a Resource ID");
            return;
        }
        state.addResource(new ResourceNode(id, 1));
        statusLabel.setText("✓ Added resource " + id);
        updateUI();
        resourceIdInput.clear();
    }

    @FXML
    public void handleRequest() {
        String pid = requestProcessInput.getText().trim();
        String rid = requestResourceInput.getText().trim();
        
        if (pid.isEmpty() || rid.isEmpty()) {
            statusLabel.setText("⚠ Enter both Process ID and Resource ID for request");
            return;
        }

        ProcessNode p = state.getProcesses().stream()
            .filter(x -> x.getId().equals(pid))
            .findFirst()
            .orElse(null);
        
        ResourceNode r = state.getResources().stream()
            .filter(x -> x.getId().equals(rid))
            .findFirst()
            .orElse(null);

        if (p == null) {
            statusLabel.setText("✗ Process '" + pid + "' not found. Add it first!");
            return;
        }
        
        if (r == null) {
            statusLabel.setText("✗ Resource '" + rid + "' not found. Add it first!");
            return;
        }

        // Try to allocate first
        boolean allocated = state.assignResource(r, p);
        
        if (allocated) {
            // Only record the request if allocation failed
            // If allocated, we don't need to keep the request
            statusLabel.setText("✓ Allocated " + rid + " to " + pid);
        } else {
            // Resource is not available, record the request
            state.requestResource(p, r);
            statusLabel.setText("⏳ " + pid + " is waiting for " + rid);
        }
        
        updateUI();
    }

    @FXML
    public void handleDetect() {
        List<ProcessNode> cycle = DeadlockDetector.detectCycle(state);
        if (cycle.isEmpty()) {
            statusLabel.setText("✓ No deadlock detected");
        } else {
            String cycleStr = String.join(" → ", 
                cycle.stream().map(ProcessNode::getId).toList());
            statusLabel.setText("✗ DEADLOCK DETECTED: " + cycleStr + " → (cycle)");
        }
        updateUI();
    }

    @FXML
    public void handleRecover() {
        List<ProcessNode> cycle = DeadlockDetector.detectCycle(state);
        if (cycle.isEmpty()) {
            statusLabel.setText("No deadlock to recover");
            return;
        }
        ProcessNode victim = DeadlockResolver.selectVictim(cycle);
        if (victim != null) {
            DeadlockResolver.recover(state, victim);
            statusLabel.setText("✓ RECOVERED: Terminated " + victim.getId());
        }
        updateUI();
    }

    @FXML
    public void handleClear() {
        state = new SystemState();
        statusLabel.setText("✓ Cleared all processes and resources");
        updateUI();
    }

    private void updateUI() {
        List<ProcessNode> cycle = DeadlockDetector.detectCycle(state);
        visualizer.drawGraph(state, cycle);
    }
}