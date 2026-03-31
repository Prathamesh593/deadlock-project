package com.team.deadlock.view;

import com.team.deadlock.model.ProcessNode;
import com.team.deadlock.model.ResourceNode;
import com.team.deadlock.model.SystemState;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GraphVisualizer {
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final Map<ProcessNode, Double> processYPositions = new HashMap<>();
    private final Map<ResourceNode, Double> resourceYPositions = new HashMap<>();

    public GraphVisualizer(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
    }

    public void clearCanvas() {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    public void drawGraph(SystemState state, List<ProcessNode> deadlockedProcesses) {
        clearCanvas();

        double width = canvas.getWidth();
        double height = canvas.getHeight();
        double pX = width * 0.2;
        double rX = width * 0.8;
        
        List<ProcessNode> processes = state.getProcesses();
        List<ResourceNode> resources = state.getResources();
        
        int maxCount = Math.max(processes.size(), resources.size());
        double spacing = maxCount > 0 ? (height - 100) / maxCount : 60;

        processYPositions.clear();
        resourceYPositions.clear();

        // Draw processes
        for (int i = 0; i < processes.size(); i++) {
            ProcessNode p = processes.get(i);
            double y = 60 + i * spacing;
            processYPositions.put(p, y);
            boolean deadlocked = deadlockedProcesses.contains(p);
            drawProcess(pX, y, p.getId(), deadlocked);
        }

        // Draw resources
        for (int i = 0; i < resources.size(); i++) {
            ResourceNode r = resources.get(i);
            double y = 60 + i * spacing;
            resourceYPositions.put(r, y);
            drawResource(rX, y, r.getId(), r.getAvailableInstances());
        }

        // Draw request edges (P -> R) in GRAY DASHED
        gc.setLineWidth(2);
        gc.setStroke(Color.DARKGRAY);
        for (Map.Entry<ProcessNode, Set<ResourceNode>> e : state.getRequests().entrySet()) {
            ProcessNode p = e.getKey();
            Double py = processYPositions.get(p);
            if (py == null) continue;
            
            for (ResourceNode r : e.getValue()) {
                Double ry = resourceYPositions.get(r);
                if (ry == null) continue;
                drawDashedArrow(pX + 35, py, rX - 35, ry, Color.DARKGRAY);
            }
        }

        // Draw allocation edges (R -> P) in GREEN SOLID
        gc.setLineWidth(2.5);
        gc.setStroke(Color.FORESTGREEN);
        for (Map.Entry<ResourceNode, ProcessNode> e : state.getAllocations().entrySet()) {
            ResourceNode r = e.getKey();
            ProcessNode p = e.getValue();
            Double ry = resourceYPositions.get(r);
            Double py = processYPositions.get(p);
            
            if (ry == null || py == null) continue;
            drawSolidArrow(rX - 35, ry, pX + 35, py, Color.FORESTGREEN);
        }
    }

    private void drawProcess(double x, double y, String id, boolean deadlocked) {
        gc.setFill(deadlocked ? Color.SALMON : Color.LIGHTBLUE);
        gc.fillOval(x - 30, y - 30, 60, 60);
        gc.setStroke(deadlocked ? Color.DARKRED : Color.BLACK);
        gc.setLineWidth(deadlocked ? 3 : 2);
        gc.strokeOval(x - 30, y - 30, 60, 60);
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(14));
        gc.fillText(id, x - 10, y + 6);
    }

    private void drawResource(double x, double y, String id, int available) {
        gc.setFill(Color.LIGHTGOLDENRODYELLOW);
        gc.fillRect(x - 30, y - 30, 60, 60);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeRect(x - 30, y - 30, 60, 60);
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(11));
        gc.fillText(id, x - 15, y - 5);
        gc.fillText("(" + available + ")", x - 12, y + 12);
    }

    private void drawDashedArrow(double x1, double y1, double x2, double y2, Color color) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.sqrt(dx * dx + dy * dy);
        
        if (dist < 1) return;
        
        double ux = dx / dist;
        double uy = dy / dist;
        double traveled = 0;
        
        gc.setStroke(color);
        gc.setLineWidth(1.5);
        
        // Draw dashes
        while (traveled < dist - 10) {
            double sx = x1 + ux * traveled;
            double sy = y1 + uy * traveled;
            double ex = x1 + ux * (traveled + 8);
            double ey = y1 + uy * (traveled + 8);
            gc.strokeLine(sx, sy, ex, ey);
            traveled += 13;
        }
        
        // Draw arrowhead
        drawArrowHead(x2, y2, ux, uy, color);
    }

    private void drawSolidArrow(double x1, double y1, double x2, double y2, Color color) {
        gc.setStroke(color);
        gc.setLineWidth(2.5);
        gc.strokeLine(x1, y1, x2, y2);
        
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.sqrt(dx * dx + dy * dy);
        
        if (dist < 1) return;
        
        double ux = dx / dist;
        double uy = dy / dist;
        drawArrowHead(x2, y2, ux, uy, color);
    }

    private void drawArrowHead(double x, double y, double ux, double uy, Color color) {
        gc.setFill(color);
        double len = 12;
        double width = 8;
        
        double baseX = x - ux * len;
        double baseY = y - uy * len;
        
        double[] xPoints = {x, baseX - uy * width, baseX + uy * width};
        double[] yPoints = {y, baseY + ux * width, baseY - ux * width};
        
        gc.fillPolygon(xPoints, yPoints, 3);
    }
}