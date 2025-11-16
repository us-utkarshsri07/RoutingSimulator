package com.simulator.view;
import com.simulator.model.Link;
import com.simulator.model.NetworkGraph;
import com.simulator.model.Router;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DrawingPanel extends JPanel {
    NetworkGraph graph; // Keep a reference to your model

    public enum Mode { NONE, ADD_ROUTER, ADD_LINK }
    private Mode mode = Mode.NONE;
    private Router firstForLink;
    private Runnable updateCallback; // notify GUI to refresh tables

    public DrawingPanel(NetworkGraph graph) {
        this.graph = graph;
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (mode == Mode.ADD_ROUTER) {
                    String name = "R" + (graph.getRouters().size() + 1);
                    Router r = new Router(name, e.getX(), e.getY());
                    graph.addRouter(r);
                    repaint();
                } else if (mode == Mode.ADD_LINK) {
                    Router r = findRouterAt(e.getX(), e.getY());
                    if (r != null) {
                        if (firstForLink == null) {
                            firstForLink = r;
                        } else if (firstForLink != r) {
                            String input = JOptionPane.showInputDialog(DrawingPanel.this, "Link cost (positive integer):", "1");
                            int cost = 1;
                            if (input != null) {
                                try {
                                    int parsed = Integer.parseInt(input.trim());
                                    if (parsed > 0) cost = parsed;
                                } catch (NumberFormatException ex) {
                                    // keep default cost
                                }
                            }
                            graph.addLink(firstForLink, r, cost);
                            firstForLink = null;
                            repaint();
                            if (updateCallback != null) updateCallback.run();
                        }
                    }
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Draw all the links
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        for (Link link : graph.getLinks()) {
            g2.drawLine(link.router1.x, link.router1.y, link.router2.x, link.router2.y);
            
            // Draw the cost
            String costStr = String.valueOf(link.cost);
            int midX = (link.router1.x + link.router2.x) / 2;
            int midY = (link.router1.y + link.router2.y) / 2;
            g2.setColor(Color.RED);
            g2.drawString(costStr, midX, midY);
        }

        // 2. Draw all the routers (nodes)
        for (Router router : graph.getRouters()) {
            g2.setColor(Color.BLUE);
            g2.fillOval(router.x - 15, router.y - 15, 30, 30); // Draw a circle
            
            g2.setColor(Color.WHITE);
            g2.drawString(router.name, router.x - 5, router.y + 5); // Draw the name
        }
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        if (mode != Mode.ADD_LINK) firstForLink = null;
    }

    public Mode getMode() { return mode; }

    public void setUpdateCallback(Runnable r) { this.updateCallback = r; }

    private Router findRouterAt(int x, int y) {
        for (Router r : graph.getRouters()) {
            int dx = r.x - x; int dy = r.y - y;
            if (dx*dx + dy*dy <= 20*20) return r;
        }
        return null;
    }
}