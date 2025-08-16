package com.sampledistribution.gui;

import com.sampledistribution.SampleDistributionApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URL;

/**
 * Desktop GUI Application using Swing
 * Equivalent to the Python Tkinter application in desktop_app_window.py
 */
public class DesktopApplication extends JFrame {
    
    private static final String APP_TITLE = "Sample Distribution System";
    private static final Color DARK_BG = new Color(45, 55, 72);
    private static final Color DARKER_BG = new Color(26, 32, 44);
    private static final Color PRIMARY_COLOR = new Color(99, 179, 237);
    
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JTextArea infoTextArea;
    private JButton openBrowserButton;
    private JButton refreshButton;
    
    private int springBootPort;
    private ConfigurableApplicationContext springContext;
    private boolean applicationRunning = false;
    private Thread springBootThread;

    public DesktopApplication() {
        super(APP_TITLE);
        initializeGUI();
        startSpringBootApplication();
    }

    /**
     * Initialize the GUI components
     */
    private void initializeGUI() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);
        
        // Set dark theme
        setupDarkTheme();
        
        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(DARK_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title panel
        JPanel titlePanel = createTitlePanel();
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Status panel
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Window closing event
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onClosing();
            }
        });
    }

    /**
     * Setup dark theme for Swing components
     */
    private void setupDarkTheme() {
        // Set custom colors
        getContentPane().setBackground(DARK_BG);
    }

    /**
     * Create title panel
     */
    private JPanel createTitlePanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(DARK_BG);
        
        JLabel titleLabel = new JLabel(APP_TITLE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(PRIMARY_COLOR);
        panel.add(titleLabel);
        
        return panel;
    }

    /**
     * Create status panel with progress and info area
     */
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(DARK_BG);
        
        // Status header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(DARK_BG);
        
        statusLabel = new JLabel("Initializing application...");
        statusLabel.setForeground(Color.WHITE);
        headerPanel.add(statusLabel, BorderLayout.WEST);
        
        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(100, 20));
        headerPanel.add(progressBar, BorderLayout.EAST);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        
        // Info text area
        infoTextArea = new JTextArea();
        infoTextArea.setBackground(DARKER_BG);
        infoTextArea.setForeground(Color.WHITE);
        infoTextArea.setFont(new Font("Arial", Font.PLAIN, 11));
        infoTextArea.setEditable(false);
        infoTextArea.setLineWrap(true);
        infoTextArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(infoTextArea);
        scrollPane.setBorder(BorderFactory.createLoweredBevelBorder());
        scrollPane.setPreferredSize(new Dimension(0, 400));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    /**
     * Create button panel
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(DARK_BG);
        
        openBrowserButton = new JButton("Open in Browser");
        openBrowserButton.setEnabled(false);
        openBrowserButton.addActionListener(this::openInBrowser);
        panel.add(openBrowserButton);
        
        refreshButton = new JButton("Refresh");
        refreshButton.setEnabled(false);
        refreshButton.addActionListener(this::refreshContent);
        panel.add(refreshButton);
        
        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> onClosing());
        panel.add(exitButton);
        
        return panel;
    }

    /**
     * Start Spring Boot application in background thread
     */
    private void startSpringBootApplication() {
        springBootThread = new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> statusLabel.setText("Finding available port..."));
                
                // Find free port
                springBootPort = findFreePort();
                
                SwingUtilities.invokeLater(() -> statusLabel.setText("Starting Spring Boot server on port " + springBootPort + "..."));
                
                // Set system property for Spring Boot port
                System.setProperty("server.port", String.valueOf(springBootPort));
                
                // Start Spring Boot application
                springContext = SpringApplication.run(SampleDistributionApplication.class);
                
                // Wait for application to be ready
                SwingUtilities.invokeLater(this::checkApplicationStatus);
                
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> showError("Error starting application: " + e.getMessage()));
            }
        });
        
        springBootThread.setDaemon(true);
        springBootThread.start();
    }

    /**
     * Check if Spring Boot application is running
     */
    private void checkApplicationStatus() {
        Timer timer = new Timer(2000, new ActionListener() {
            private int attempts = 0;
            private final int maxAttempts = 30; // 1 minute total
            
            @Override
            public void actionPerformed(ActionEvent e) {
                attempts++;
                
                if (isApplicationRunning()) {
                    ((Timer) e.getSource()).stop();
                    applicationRunning = true;
                    progressBar.setIndeterminate(false);
                    progressBar.setValue(100);
                    statusLabel.setText("Application running on port " + springBootPort);
                    openBrowserButton.setEnabled(true);
                    refreshButton.setEnabled(true);
                    loadApplicationContent();
                } else if (attempts >= maxAttempts) {
                    ((Timer) e.getSource()).stop();
                    showError("Application failed to start within timeout period");
                }
            }
        });
        timer.start();
    }

    /**
     * Check if application is responding
     */
    private boolean isApplicationRunning() {
        try {
            URL url = new URL("http://127.0.0.1:" + springBootPort + "/");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            return connection.getResponseCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Load application content in info area
     */
    private void loadApplicationContent() {
        String content = String.format("""
            Sample Distribution System
            
            ✅ Application started successfully!
            🌐 Server running at: http://127.0.0.1:%d
            
            📋 How to use:
            1. Click "Open in Browser" to use the full interface
            2. Or access directly: http://127.0.0.1:%d
            
            🔧 Features:
            • Initialize experiments with custom sample counts
            • Redistribute groups into subgroups across multiple stages
            • Export distribution data as text files
            • Interactive group management with real-time validation
            
            🎯 Web Interface Available:
            The application is running as a local web server. Use the
            "Open in Browser" button to access the complete interface with all
            sample distribution features.
            
            📊 Status: Ready for use
            🔒 Security: Local access only (127.0.0.1)
            """, springBootPort, springBootPort);
        
        infoTextArea.setText(content);
        infoTextArea.setCaretPosition(0);
    }

    /**
     * Open application in default browser
     */
    private void openInBrowser(ActionEvent e) {
        if (applicationRunning) {
            try {
                Desktop.getDesktop().browse(URI.create("http://127.0.0.1:" + springBootPort));
            } catch (IOException ex) {
                showError("Failed to open browser: " + ex.getMessage());
            }
        }
    }

    /**
     * Refresh content display
     */
    private void refreshContent(ActionEvent e) {
        if (applicationRunning) {
            loadApplicationContent();
        } else {
            infoTextArea.setText("⚠️ Application not running yet...");
        }
    }

    /**
     * Handle application closing
     */
    private void onClosing() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "Close Sample Distribution System?",
            "Exit",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (option == JOptionPane.YES_OPTION) {
            // Stop Spring Boot application
            if (springContext != null) {
                try {
                    springContext.close();
                } catch (Exception e) {
                    // Ignore closing errors
                }
            }
            
            System.exit(0);
        }
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        progressBar.setIndeterminate(false);
        statusLabel.setText("Application error");
        infoTextArea.setText("❌ Error: " + message);
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * Find a free port for the application
     */
    private int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    /**
     * Main method to run the desktop application
     */
    public static void main(String[] args) {
        // Set system properties for better GUI appearance
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        
        SwingUtilities.invokeLater(() -> {
            try {
                new DesktopApplication().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                    null,
                    "Error starting application: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}