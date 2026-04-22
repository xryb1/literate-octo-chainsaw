import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.concurrent.CompletableFuture;

public class EcoSys extends JFrame {
    private static final int GRID_SIZE = 60;
    private static final int CELL_SIZE = 12;
    private static final int FPS_DELAY = 1000 / 30; // 30 FPS

    private SimulationPanel simulationPanel;
    private SidebarPanel sidebarPanel;
    private JTextArea consoleArea;
    private SimulationEngine engine;
    private Timer simulationTimer;

    private SimulationEngine.CellType selectedBrush = SimulationEngine.CellType.PRODUCER;

    public EcoSys() {
        setTitle("ECO_SYS - Vitality Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(new Color(26, 26, 26));

        engine = new SimulationEngine(GRID_SIZE);
        
        setLayout(new BorderLayout());

        simulationPanel = new SimulationPanel();
        add(simulationPanel, BorderLayout.CENTER);

        sidebarPanel = new SidebarPanel();
        add(sidebarPanel, BorderLayout.EAST);

        setupConsole();

        // Simulation Loop
        simulationTimer = new Timer(FPS_DELAY, e -> {
            engine.update();
            simulationPanel.repaint();
            updateStats();
        });
        simulationTimer.start();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setupConsole() {
        consoleArea = new JTextArea(6, 50);
        consoleArea.setBackground(new Color(15, 15, 15));
        consoleArea.setForeground(new Color(0, 255, 150));
        consoleArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        consoleArea.setEditable(false);
        consoleArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(consoleArea);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(50, 50, 50)));
        add(scrollPane, BorderLayout.SOUTH);
        
        log("ECO_SYS Kernel v1.0.0 Online");
        log("Weather synchronization module standby.");
    }

    public void log(String message) {
        consoleArea.append("> " + message + "\n");
        consoleArea.setCaretPosition(consoleArea.getDocument().getLength());
    }

    private void updateStats() {
        // Could update labels in sidebar here if added
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
        SwingUtilities.invokeLater(EcoSys::new);
    }

    // --- Inner Panels ---

    class SimulationPanel extends JPanel {
        public SimulationPanel() {
            setPreferredSize(new Dimension(GRID_SIZE * CELL_SIZE, GRID_SIZE * CELL_SIZE));
            setBackground(new Color(20, 20, 20));
            
            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) { paint(e); }
                @Override
                public void mouseDragged(MouseEvent e) { paint(e); }
                
                private void paint(MouseEvent e) {
                    int col = e.getX() / CELL_SIZE;
                    int row = e.getY() / CELL_SIZE;
                    engine.setCell(row, col, selectedBrush);
                    repaint();
                }
            };
            addMouseListener(mouseHandler);
            addMouseMotionListener(mouseHandler);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            int[][] grid = engine.getGrid();

            for (int r = 0; r < GRID_SIZE; r++) {
                for (int c = 0; c < GRID_SIZE; c++) {
                    if (grid[r][c] != 0) {
                        if (grid[r][c] == 1) g2.setColor(new Color(46, 204, 113));
                        else if (grid[r][c] == 2) g2.setColor(new Color(231, 76, 60));
                        else if (grid[r][c] == 3) g2.setColor(new Color(52, 152, 219));
                        
                        g2.fillRoundRect(c * CELL_SIZE + 1, r * CELL_SIZE + 1, 
                                       CELL_SIZE - 2, CELL_SIZE - 2, 4, 4);
                    } else {
                        g2.setColor(new Color(30, 30, 30));
                        g2.drawRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    }
                }
            }
        }
    }

    class SidebarPanel extends JPanel {
        private JLabel weatherLabel;
        private JLabel tempLabel;

        public SidebarPanel() {
            setPreferredSize(new Dimension(220, 0));
            setBackground(new Color(30, 30, 30));
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(25, 15, 25, 15));

            JLabel title = new JLabel("BIOME CONTROL");
            title.setForeground(Color.LIGHT_GRAY);
            title.setFont(new Font("Segoe UI", Font.BOLD, 16));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(title);
            
            add(Box.createVerticalStrut(30));

            addBrushButton("PRODUCER (GREEN)", new Color(46, 204, 113), SimulationEngine.CellType.PRODUCER);
            addBrushButton("CONSUMER (RED)", new Color(231, 76, 60), SimulationEngine.CellType.CONSUMER);
            addBrushButton("OBSTACLE (BLUE)", new Color(52, 152, 219), SimulationEngine.CellType.OBSTACLE);
            addBrushButton("ERASER", new Color(100, 100, 100), SimulationEngine.CellType.EMPTY);

            add(Box.createVerticalGlue());

            JPanel weatherBox = new JPanel();
            weatherBox.setLayout(new BoxLayout(weatherBox, BoxLayout.Y_AXIS));
            weatherBox.setBackground(new Color(40, 40, 40));
            weatherBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            weatherLabel = new JLabel("Weather: Unknown");
            weatherLabel.setForeground(Color.WHITE);
            tempLabel = new JLabel("Temp: --°C");
            tempLabel.setForeground(Color.WHITE);
            
            weatherBox.add(weatherLabel);
            weatherBox.add(tempLabel);
            add(weatherBox);

            add(Box.createVerticalStrut(10));

            JButton syncBtn = new JButton("SYNC WEATHER");
            syncBtn.setMaximumSize(new Dimension(190, 40));
            syncBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            syncBtn.setBackground(new Color(0, 120, 215));
            syncBtn.setForeground(Color.WHITE);
            syncBtn.setFocusPainted(false);
            syncBtn.addActionListener(e -> syncWeather());
            add(syncBtn);
        }

        private void addBrushButton(String text, Color color, SimulationEngine.CellType type) {
            JButton btn = new JButton(text);
            btn.setMaximumSize(new Dimension(190, 35));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setBackground(color);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.addActionListener(e -> {
                selectedBrush = type;
                log("Brush Switched: " + type);
            });
            add(btn);
            add(Box.createVerticalStrut(10));
        }

        private void syncWeather() {
            log("Attempting weather sync...");
            WeatherService.fetchWeather()
                .thenAccept(data -> SwingUtilities.invokeLater(() -> {
                    weatherLabel.setText("Weather: " + data.condition);
                    tempLabel.setText("Temp: " + data.temp + "°C");
                    
                    log("Weather Synced: " + data.temp + "°C - " + data.condition);
                    
                    // Adjust simulation logic
                    if (data.condition.toLowerCase().contains("rain")) {
                        engine.setGrowthRate(0.15); // High growth
                        log("Environment Alert: Rain detected. Growth rate BOOSTED.");
                    } else if (data.temp > 30) {
                        engine.setGrowthRate(0.02); // Heat wave
                        log("Environment Alert: Heat wave. Growth rate REDUCED.");
                    } else {
                        engine.setGrowthRate(0.06);
                    }
                }))
                .exceptionally(ex -> {
                    SwingUtilities.invokeLater(() -> log("Sync Error: " + ex.getMessage()));
                    return null;
                });
        }
    }
}
