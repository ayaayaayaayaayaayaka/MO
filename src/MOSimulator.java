import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

/**
 * 多目的最適化シミュレータ
 * MOFA（Firefly Algorithm）とMOHS（Harmony Search）を統合
 * パレートフロントの視覚化と評価指標の計算
 */
public class MOSimulator extends JFrame {
    
    // GUI Components
    private JPanel controlPanel;
    private JPanel graphPanel;
    private ParetoFrontPanel paretoPanel;
    private JComboBox<String> algorithmCombo;
    private JComboBox<String> problemCombo;
    private JTextField populationField;
    private JTextField generationField;
    private JButton startButton;
    private JButton stopButton;
    private JButton compareButton;
    private JTextArea logArea;
    private JLabel statusLabel;
    private JLabel metricsLabel;
    
    // Algorithm instances
    private MultiObjectiveFirefly mofa;
    private MultiObjectiveHarmonySearch mohs;
    private Thread optimizationThread;
    private volatile boolean isRunning = false;
    
    // Results storage
    private List<MOSolution> currentResults;
    private List<MOSolution> mofaResults;
    private List<MOSolution> mohsResults;
    private int currentProblem = MOTestFunctions.SCH;
    
    public MOSimulator() {
        super("Multi-Objective Optimization Simulator - MOFA & MOHS");
        initializeGUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
    }
    
    private void initializeGUI() {
        setLayout(new BorderLayout(10, 10));
        
        // Control Panel (Left)
        controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.WEST);
        
        // Graph Panel (Center)
        paretoPanel = new ParetoFrontPanel();
        JScrollPane graphScrollPane = new JScrollPane(paretoPanel);
        graphScrollPane.setBorder(BorderFactory.createTitledBorder("Pareto Front"));
        add(graphScrollPane, BorderLayout.CENTER);
        
        // Log Panel (Bottom)
        logArea = new JTextArea(8, 60);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane logScrollPane = new JScrollPane(logArea);
        logScrollPane.setBorder(BorderFactory.createTitledBorder("Log"));
        add(logScrollPane, BorderLayout.SOUTH);
        
        // Status Bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("Ready");
        metricsLabel = new JLabel("");
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createHorizontalStrut(50));
        statusPanel.add(metricsLabel);
        add(statusPanel, BorderLayout.NORTH);
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setPreferredSize(new Dimension(280, 600));
        
        // Algorithm Selection
        JPanel algoPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        algoPanel.setBorder(BorderFactory.createTitledBorder("Algorithm"));
        String[] algorithms = {"MOFA (Firefly)", "MOHS (Harmony Search)", "Both (Compare)"};
        algorithmCombo = new JComboBox<>(algorithms);
        algoPanel.add(new JLabel("Select Algorithm:"));
        algoPanel.add(algorithmCombo);
        panel.add(algoPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Problem Selection
        JPanel problemPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        problemPanel.setBorder(BorderFactory.createTitledBorder("Problem"));
        problemCombo = new JComboBox<>(MOTestFunctions.PROBLEM_NAMES);
        problemCombo.addActionListener(e -> {
            currentProblem = problemCombo.getSelectedIndex();
            updateProblemDescription();
        });
        problemPanel.add(new JLabel("Select Problem:"));
        problemPanel.add(problemCombo);
        panel.add(problemPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Problem Description
        JPanel descPanel = new JPanel(new BorderLayout());
        descPanel.setBorder(BorderFactory.createTitledBorder("Problem Description"));
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setText(MOTestFunctions.getDescription(currentProblem));
        problemCombo.addActionListener(e -> {
            descArea.setText(MOTestFunctions.getDescription(problemCombo.getSelectedIndex()));
        });
        descPanel.add(new JScrollPane(descArea), BorderLayout.CENTER);
        panel.add(descPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Parameters
        JPanel paramPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        paramPanel.setBorder(BorderFactory.createTitledBorder("Parameters"));
        paramPanel.add(new JLabel("Population:"));
        populationField = new JTextField("50");
        paramPanel.add(populationField);
        paramPanel.add(new JLabel("Generations:"));
        generationField = new JTextField("200");
        paramPanel.add(generationField);
        panel.add(paramPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Control"));
        
        startButton = new JButton("Start Optimization");
        startButton.addActionListener(e -> startOptimization());
        buttonPanel.add(startButton);
        
        stopButton = new JButton("Stop");
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopOptimization());
        buttonPanel.add(stopButton);
        
        compareButton = new JButton("Compare Algorithms");
        compareButton.addActionListener(e -> compareAlgorithms());
        buttonPanel.add(compareButton);
        
        panel.add(buttonPanel);
        panel.add(Box.createVerticalStrut(10));
        
        // Metrics Display
        JPanel metricsPanel = new JPanel(new GridLayout(6, 1, 2, 2));
        metricsPanel.setBorder(BorderFactory.createTitledBorder("Metrics"));
        metricsPanel.add(new JLabel("RNI: -"));
        metricsPanel.add(new JLabel("CR: -"));
        metricsPanel.add(new JLabel("Spread: -"));
        metricsPanel.add(new JLabel("Hypervolume: -"));
        metricsPanel.add(new JLabel("Non-dominated: -"));
        metricsPanel.add(new JLabel("Total solutions: -"));
        panel.add(metricsPanel);
        
        // Legend
        JPanel legendPanel = new JPanel(new GridLayout(4, 1, 2, 2));
        legendPanel.setBorder(BorderFactory.createTitledBorder("Legend"));
        legendPanel.add(createLegendItem(Color.BLUE, "MOFA Results"));
        legendPanel.add(createLegendItem(Color.RED, "MOHS Results"));
        legendPanel.add(createLegendItem(Color.GREEN, "True Pareto Front"));
        legendPanel.add(createLegendItem(Color.GRAY, "Dominated Solutions"));
        panel.add(legendPanel);
        
        return panel;
    }
    
    private JPanel createLegendItem(Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JPanel colorBox = new JPanel();
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(15, 15));
        item.add(colorBox);
        item.add(new JLabel(text));
        return item;
    }
    
    private void updateProblemDescription() {
        log("Problem changed to: " + MOTestFunctions.PROBLEM_NAMES[currentProblem]);
    }
    
    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    private void updateMetrics(List<MOSolution> solutions, String algorithmName) {
        if (solutions == null || solutions.isEmpty()) return;
        
        List<MOSolution> nonDominated = ParetoUtils.getNonDominatedSolutions(solutions);
        double rni = ParetoUtils.calculateRNI(solutions);
        double cr = ParetoUtils.calculateCR(nonDominated);
        double spread = ParetoUtils.calculateSpread(nonDominated);
        double hv = ParetoUtils.calculateHypervolume2D(nonDominated, new double[]{1.5, 1.5});
        
        String metricsText = String.format(
            "%s - RNI: %.4f | CR: %.6f | Spread: %.4f | HV: %.6f | Non-dom: %d/%d",
            algorithmName, rni, cr, spread, hv, nonDominated.size(), solutions.size()
        );
        
        SwingUtilities.invokeLater(() -> metricsLabel.setText(metricsText));
        
        log(String.format("\n=== %s Metrics ===", algorithmName));
        log(String.format("RNI (Ratio of Non-dominated): %.4f", rni));
        log(String.format("CR (Cover Rate): %.6f", cr));
        log(String.format("Spread: %.4f", spread));
        log(String.format("Hypervolume: %.6f", hv));
        log(String.format("Non-dominated solutions: %d / %d", nonDominated.size(), solutions.size()));
    }
    
    private void startOptimization() {
        if (isRunning) return;
        
        int population = Integer.parseInt(populationField.getText());
        int generations = Integer.parseInt(generationField.getText());
        int selectedAlgorithm = algorithmCombo.getSelectedIndex();
        currentProblem = problemCombo.getSelectedIndex();
        
        isRunning = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        compareButton.setEnabled(false);
        
        optimizationThread = new Thread(() -> {
            try {
                if (selectedAlgorithm == 0 || selectedAlgorithm == 2) {
                    // MOFA
                    log("\n--- Starting MOFA ---");
                    statusLabel.setText("Running MOFA...");
                    
                    mofa = new MultiObjectiveFirefly(currentProblem);
                    mofa.setParameters(population, generations, 0.5, 1.0, 1.0);
                    mofaResults = mofa.optimize();
                    
                    if (!isRunning) return;
                    
                    SwingUtilities.invokeLater(() -> {
                        paretoPanel.setMofaResults(mofaResults);
                        paretoPanel.setProblemType(currentProblem);
                        paretoPanel.repaint();
                    });
                    
                    updateMetrics(mofaResults, "MOFA");
                }
                
                if (selectedAlgorithm == 1 || selectedAlgorithm == 2) {
                    // MOHS
                    log("\n--- Starting MOHS ---");
                    statusLabel.setText("Running MOHS...");
                    
                    mohs = new MultiObjectiveHarmonySearch(currentProblem);
                    mohs.setParameters(population, generations, 0.9, 0.3, 0.01);
                    mohsResults = mohs.optimize();
                    
                    if (!isRunning) return;
                    
                    SwingUtilities.invokeLater(() -> {
                        paretoPanel.setMohsResults(mohsResults);
                        paretoPanel.setProblemType(currentProblem);
                        paretoPanel.repaint();
                    });
                    
                    updateMetrics(mohsResults, "MOHS");
                }
                
                statusLabel.setText("Optimization completed");
                log("\n=== Optimization Completed ===");
                
            } catch (Exception e) {
                log("Error: " + e.getMessage());
                e.printStackTrace();
            } finally {
                isRunning = false;
                SwingUtilities.invokeLater(() -> {
                    startButton.setEnabled(true);
                    stopButton.setEnabled(false);
                    compareButton.setEnabled(true);
                });
            }
        });
        
        optimizationThread.start();
    }
    
    private void stopOptimization() {
        isRunning = false;
        statusLabel.setText("Stopped");
        log("Optimization stopped by user");
    }
    
    private void compareAlgorithms() {
        if (mofaResults == null || mohsResults == null) {
            log("Please run both algorithms first (select 'Both')");
            return;
        }
        
        log("\n=== Algorithm Comparison ===");
        
        // Coverage metric
        double coverageMOFA = ParetoUtils.calculateCoverage(mofaResults, mohsResults);
        double coverageMOHS = ParetoUtils.calculateCoverage(mohsResults, mofaResults);
        
        log(String.format("Coverage(MOFA, MOHS) = %.4f (MOFA dominates %.1f%% of MOHS)", 
                         coverageMOFA, coverageMOFA * 100));
        log(String.format("Coverage(MOHS, MOFA) = %.4f (MOHS dominates %.1f%% of MOFA)", 
                         coverageMOHS, coverageMOHS * 100));
        
        // Hypervolume comparison
        double[] refPoint = {1.5, 1.5};
        List<MOSolution> mofaNonDom = ParetoUtils.getNonDominatedSolutions(mofaResults);
        List<MOSolution> mohsNonDom = ParetoUtils.getNonDominatedSolutions(mohsResults);
        
        double hvMOFA = ParetoUtils.calculateHypervolume2D(mofaNonDom, refPoint);
        double hvMOHS = ParetoUtils.calculateHypervolume2D(mohsNonDom, refPoint);
        
        log(String.format("Hypervolume MOFA: %.6f", hvMOFA));
        log(String.format("Hypervolume MOHS: %.6f", hvMOHS));
        
        if (hvMOFA > hvMOHS) {
            log("Winner (Hypervolume): MOFA");
        } else if (hvMOHS > hvMOFA) {
            log("Winner (Hypervolume): MOHS");
        } else {
            log("Tie (Hypervolume)");
        }
        
        // Combined non-dominated front
        List<MOSolution> combined = new ArrayList<>();
        combined.addAll(mofaResults);
        combined.addAll(mohsResults);
        List<MOSolution> combinedNonDom = ParetoUtils.getNonDominatedSolutions(combined);
        
        int fromMOFA = 0, fromMOHS = 0;
        for (MOSolution sol : combinedNonDom) {
            if (mofaResults.contains(sol)) fromMOFA++;
            else fromMOHS++;
        }
        
        log(String.format("Combined Pareto front: %d solutions (MOFA: %d, MOHS: %d)",
                         combinedNonDom.size(), fromMOFA, fromMOHS));
    }
    
    /**
     * パレートフロント描画パネル
     */
    class ParetoFrontPanel extends JPanel {
        private List<MOSolution> mofaResults;
        private List<MOSolution> mohsResults;
        private int problemType = MOTestFunctions.SCH;
        
        private double xMin = 0, xMax = 1, yMin = 0, yMax = 1;
        private int margin = 60;
        
        public ParetoFrontPanel() {
            setPreferredSize(new Dimension(700, 600));
            setBackground(Color.WHITE);
        }
        
        public void setMofaResults(List<MOSolution> results) {
            this.mofaResults = results;
            updateBounds();
        }
        
        public void setMohsResults(List<MOSolution> results) {
            this.mohsResults = results;
            updateBounds();
        }
        
        public void setProblemType(int type) {
            this.problemType = type;
            updateBounds();
        }
        
        private void updateBounds() {
            xMin = 0; xMax = 1; yMin = 0; yMax = 1;
            
            List<MOSolution> allSolutions = new ArrayList<>();
            if (mofaResults != null) allSolutions.addAll(mofaResults);
            if (mohsResults != null) allSolutions.addAll(mohsResults);
            
            if (!allSolutions.isEmpty()) {
                xMin = Double.MAX_VALUE; xMax = Double.MIN_VALUE;
                yMin = Double.MAX_VALUE; yMax = Double.MIN_VALUE;
                
                for (MOSolution sol : allSolutions) {
                    double x = sol.getObjective(0);
                    double y = sol.getObjective(1);
                    xMin = Math.min(xMin, x);
                    xMax = Math.max(xMax, x);
                    yMin = Math.min(yMin, y);
                    yMax = Math.max(yMax, y);
                }
                
                // Add margins
                double xRange = xMax - xMin;
                double yRange = yMax - yMin;
                xMin -= xRange * 0.1;
                xMax += xRange * 0.1;
                yMin -= yRange * 0.1;
                yMax += yRange * 0.1;
            }
        }
        
        private int toScreenX(double x) {
            int width = getWidth() - 2 * margin;
            return margin + (int) ((x - xMin) / (xMax - xMin) * width);
        }
        
        private int toScreenY(double y) {
            int height = getHeight() - 2 * margin;
            return getHeight() - margin - (int) ((y - yMin) / (yMax - yMin) * height);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw axes
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(margin, getHeight() - margin, getWidth() - margin, getHeight() - margin);
            g2.drawLine(margin, margin, margin, getHeight() - margin);
            
            // Axis labels
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("f1", getWidth() / 2, getHeight() - 10);
            g2.drawString("f2", 10, getHeight() / 2);
            
            // Draw axis values
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString(String.format("%.2f", xMin), margin, getHeight() - margin + 15);
            g2.drawString(String.format("%.2f", xMax), getWidth() - margin - 20, getHeight() - margin + 15);
            g2.drawString(String.format("%.2f", yMin), 5, getHeight() - margin);
            g2.drawString(String.format("%.2f", yMax), 5, margin + 10);
            
            // Draw true Pareto front
            g2.setColor(new Color(0, 200, 0, 100));
            g2.setStroke(new BasicStroke(3));
            double[][] trueFront = MOTestFunctions.getTrueParetoFront(problemType, 100);
            for (int i = 0; i < trueFront.length - 1; i++) {
                int x1 = toScreenX(trueFront[i][0]);
                int y1 = toScreenY(trueFront[i][1]);
                int x2 = toScreenX(trueFront[i + 1][0]);
                int y2 = toScreenY(trueFront[i + 1][1]);
                g2.drawLine(x1, y1, x2, y2);
            }
            
            // Draw MOFA results
            if (mofaResults != null && !mofaResults.isEmpty()) {
                List<MOSolution> nonDom = ParetoUtils.getNonDominatedSolutions(mofaResults);
                
                // Dominated solutions (gray)
                g2.setColor(new Color(150, 150, 200, 100));
                for (MOSolution sol : mofaResults) {
                    if (!nonDom.contains(sol)) {
                        int x = toScreenX(sol.getObjective(0));
                        int y = toScreenY(sol.getObjective(1));
                        g2.fillOval(x - 3, y - 3, 6, 6);
                    }
                }
                
                // Non-dominated solutions (blue)
                g2.setColor(Color.BLUE);
                for (MOSolution sol : nonDom) {
                    int x = toScreenX(sol.getObjective(0));
                    int y = toScreenY(sol.getObjective(1));
                    g2.fillOval(x - 5, y - 5, 10, 10);
                }
            }
            
            // Draw MOHS results
            if (mohsResults != null && !mohsResults.isEmpty()) {
                List<MOSolution> nonDom = ParetoUtils.getNonDominatedSolutions(mohsResults);
                
                // Dominated solutions (gray)
                g2.setColor(new Color(200, 150, 150, 100));
                for (MOSolution sol : mohsResults) {
                    if (!nonDom.contains(sol)) {
                        int x = toScreenX(sol.getObjective(0));
                        int y = toScreenY(sol.getObjective(1));
                        g2.fillRect(x - 3, y - 3, 6, 6);
                    }
                }
                
                // Non-dominated solutions (red)
                g2.setColor(Color.RED);
                for (MOSolution sol : nonDom) {
                    int x = toScreenX(sol.getObjective(0));
                    int y = toScreenY(sol.getObjective(1));
                    g2.fillRect(x - 5, y - 5, 10, 10);
                }
            }
            
            // Title
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("Pareto Front - " + MOTestFunctions.PROBLEM_NAMES[problemType], 
                         getWidth() / 2 - 100, 30);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Use default look and feel
            }
            
            MOSimulator simulator = new MOSimulator();
            simulator.setVisible(true);
        });
    }
}
