package com.simulator.main;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import com.simulator.model.NetworkGraph;
import com.simulator.model.Router;
import com.simulator.view.DrawingPanel;

public class MainGUI {

    // --- Core Data ---
    private NetworkGraph graph;

    // --- GUI Components ---
    private JFrame frame;
    private DrawingPanel drawingPanel; // Our custom canvas
    private JPanel controlPanel;
    private JTextArea outputArea; // To display routing tables
    private JScrollPane scrollPane;

    // Buttons
    private JButton addRouterButton;
    private JButton addLinkButton;
    private JButton runDVButton;
    private JButton runLSButton;

    public MainGUI() {
        // 1. Initialize the core model
        graph = new NetworkGraph();

        // 2. Setup the main frame
        frame = new JFrame("Network Routing Simulator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 700);
        frame.setLayout(new BorderLayout());

        // 3. Create the Drawing Panel (where the graph is drawn)
        drawingPanel = new DrawingPanel(graph);
        drawingPanel.setBackground(Color.WHITE);
    drawingPanel.setUpdateCallback(this::updateOutputArea);
        frame.add(drawingPanel, BorderLayout.CENTER);

        // 4. Create the Control Panel (for buttons and output)
        controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setPreferredSize(new Dimension(300, 700));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 5. Add buttons to the control panel
        addRouterButton = new JButton("Add Router");
        addLinkButton = new JButton("Add Link");
        runDVButton = new JButton("Run Distance Vector");
        runLSButton = new JButton("Run Link State");

        // Add action listeners to buttons
        addRouterButton.addActionListener(e -> drawingPanel.setMode(DrawingPanel.Mode.ADD_ROUTER));
        addLinkButton.addActionListener(e -> drawingPanel.setMode(DrawingPanel.Mode.ADD_LINK));
        
        runDVButton.addActionListener(e -> {
            drawingPanel.setMode(DrawingPanel.Mode.NONE); // Exit other modes
            graph.runDistanceVector(); // Run the algorithm (stubbed)
            updateOutputArea(); // Update text display
            drawingPanel.repaint(); // Redraw graph (if needed)
        });

        runLSButton.addActionListener(e -> {
            drawingPanel.setMode(DrawingPanel.Mode.NONE); // Exit other modes
            // If your NetworkGraph has a parameterless LS, call it; else prompt for a source if implemented.
            graph.runLinkState();
            updateOutputArea(); // Update text display
            drawingPanel.repaint(); // Redraw graph (if needed)
        });

        // Add buttons with proper alignment
        controlPanel.add(createAlignedPanel(addRouterButton));
        controlPanel.add(createAlignedPanel(addLinkButton));
        controlPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacer
        controlPanel.add(createAlignedPanel(runDVButton));
        controlPanel.add(createAlignedPanel(runLSButton));

        // 6. Create the Output Area (for routing tables)
        controlPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Spacer
        JLabel outputLabel = new JLabel("Routing Tables:");
        outputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(outputLabel);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        scrollPane = new JScrollPane(outputArea);
        scrollPane.setPreferredSize(new Dimension(280, 400));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        controlPanel.add(scrollPane);
        
        // 7. Add panels to frame and make visible
        frame.add(controlPanel, BorderLayout.WEST);
        frame.setVisible(true);
        
    }

    // Helper method to make buttons left-aligned in the BoxLayout
    private JPanel createAlignedPanel(Component comp) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(comp);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp.getPreferredSize().height));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    // Method to update the text area with all routing tables
    private void updateOutputArea() {
        StringBuilder sb = new StringBuilder();
        for (Router router : graph.getRouters()) {
            sb.append("--- Routing Table for ").append(router.name).append(" ---\n");
            sb.append(String.format("%-12s %-8s %-10s\n", "Destination", "Cost", "Next Hop"));
            sb.append("----------------------------------\n");

            for (java.util.Map.Entry<Router, Router.RoutingEntry> e : router.routingTable.entrySet()) {
                Router destination = e.getKey();
                Router.RoutingEntry entry = e.getValue();
                if (destination != null && entry != null) {
                    sb.append(String.format("%-12s %-8s %-10s\n",
                        destination.name,
                        entry.cost == Integer.MAX_VALUE ? "Inf" : entry.cost,
                        entry.nextHop != null ? entry.nextHop.name : "N/A"));
                }
            }
            sb.append("\n");
        }
        outputArea.setText(sb.toString());
        outputArea.setCaretPosition(0); // Scroll to top
    }


    // Main method to run the application
    public static void main(String[] args) {
        // Ensure GUI updates are on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new MainGUI());
    }
}

