import javax.swing.*;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.io.File;

public class Game_View {
    private static JFrame mainWindow;
    private static View currentView;
    private static JPanel topPanel;
    private static JComboBox<String> powerupDropdown;
    private static JLabel powerupTextLabel;
    private static JSlider sfxSlider;
    private static JSlider musicSlider;
    private static final int TOP_PANEL_HEIGHT = 90;
    //private static final int DEFAULT_WIDTH = 800;
    //private static final int DEFAULT_HEIGHT = 600;

    public interface View {
        /**
         * @return the JPanel to display in the main window
         */
        JPanel getPanel();

        void onShow();

        void onHide();

        /**
         * @return a descriptive name for this view (for window title)
         */
        String getViewName();
    }

    public static void initializeWindow() {
        if (mainWindow != null) {
            return; 
        }

        mainWindow = new JFrame("🎰 CASINO GAMES 🎰");
        mainWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainWindow.setSize(1000, 700);
        mainWindow.setLocationRelativeTo(null); 
        mainWindow.setLayout(new BorderLayout());

        topPanel = new JPanel();
        topPanel.setLayout(null);
        topPanel.setBackground(new Color(25, 25, 112)); 
        topPanel.setPreferredSize(new Dimension(mainWindow.getWidth(), TOP_PANEL_HEIGHT));

        JLabel titleLabel = new JLabel("💰 Tus Power-ups");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        titleLabel.setBounds(10, 8, 110, 25);
        topPanel.add(titleLabel);

        powerupDropdown = new JComboBox<>();
        powerupDropdown.setBounds(120, 8, 370, 25);
        powerupDropdown.setToolTipText("Tus power-ups disponibles");
        powerupDropdown.setBackground(new Color(255, 215, 0)); // Gold
        powerupDropdown.setForeground(new Color(25, 25, 112));
        topPanel.add(powerupDropdown);

        powerupTextLabel = new JLabel("");
        powerupTextLabel.setBounds(120, 8, 370, 25);
        powerupTextLabel.setForeground(Color.WHITE);
        powerupTextLabel.setFont(new Font("Arial", Font.BOLD, 12));
        powerupTextLabel.setVisible(false);
        topPanel.add(powerupTextLabel);

        JLabel sfxLabel = new JLabel("SFX");
        sfxLabel.setForeground(Color.WHITE);
        sfxLabel.setFont(new Font("Arial", Font.BOLD, 11));
        sfxLabel.setBounds(520, 8, 30, 25);
        topPanel.add(sfxLabel);

        sfxSlider = new JSlider(0, 100, AudioManager.getSfxVolume());
        sfxSlider.setBounds(555, 8, 170, 25);
        sfxSlider.setBackground(new Color(25, 25, 112));
        sfxSlider.setToolTipText("Volumen global de efectos");
        topPanel.add(sfxSlider);

        JLabel musicLabel = new JLabel("MUSIC");
        musicLabel.setForeground(Color.WHITE);
        musicLabel.setFont(new Font("Arial", Font.BOLD, 11));
        musicLabel.setBounds(735, 8, 45, 25);
        topPanel.add(musicLabel);

        musicSlider = new JSlider(0, 100, AudioManager.getMusicVolume());
        musicSlider.setBounds(780, 8, 170, 25);
        musicSlider.setBackground(new Color(25, 25, 112));
        musicSlider.setToolTipText("Volumen global de música");
        topPanel.add(musicSlider);

        ChangeListener sfxListener = e -> AudioManager.setSfxVolume(sfxSlider.getValue());
        ChangeListener musicListener = e -> AudioManager.setMusicVolume(musicSlider.getValue());
        sfxSlider.addChangeListener(sfxListener);
        musicSlider.addChangeListener(musicListener);

        mainWindow.add(topPanel, BorderLayout.NORTH);
        mainWindow.setVisible(true);
    }

    public static void switchView(View newView) {
        if (mainWindow == null) {
            initializeWindow();
        }

        if (currentView != null) {
            currentView.onHide();
        }

        currentView = newView;
        mainWindow.setTitle("Casino - " + newView.getViewName());
        mainWindow.remove(mainWindow.getContentPane());
        
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(topPanel, BorderLayout.NORTH);
        contentPanel.add(newView.getPanel(), BorderLayout.CENTER);
        mainWindow.setContentPane(contentPanel);
        mainWindow.revalidate();
        mainWindow.repaint();

        currentView.onShow();
    }

    public static int getTopPanelHeight() {
        return TOP_PANEL_HEIGHT;
    }

    public static void updatePowerupDropdown(String username) {
        updatePowerupDropdown(username, null);
    }

    public static void updatePowerupDropdown(String username, String selectLabel) {
        if (powerupDropdown == null) return;

        Object prevSelection = powerupDropdown.getSelectedItem();

        String[] items = username != null ? User_Login.getInventoryDisplay(username) : new String[0];
        powerupDropdown.removeAllItems();
        for (String item : items) {
            powerupDropdown.addItem(item);
        }

        if (selectLabel != null) {
            for (int i = 0; i < items.length; i++) {
                if (items[i] != null && (items[i].startsWith(selectLabel) || items[i].equals(selectLabel))) {
                    powerupDropdown.setSelectedIndex(i);
                    return;
                }
            }
        }

        if (prevSelection != null) {
            String prev = prevSelection.toString();
            for (int i = 0; i < items.length; i++) {
                if (items[i] != null && (items[i].startsWith(prev) || items[i].equals(prev))) {
                    powerupDropdown.setSelectedIndex(i);
                    return;
                }
            }
        }
    }

    public static void showLobbyPowerupDropdown(String username) {
        if (powerupDropdown == null) return;
        updatePowerupDropdown(username, null);
        String[] items = username != null ? User_Login.getInventoryDisplay(username) : new String[0];
        powerupDropdown.setVisible(username != null && items.length > 0);
        if (powerupTextLabel != null) {
            powerupTextLabel.setVisible(false);
            powerupTextLabel.setText("");
        }
    }

    public static void hideTopPowerupDropdown() {
        if (powerupDropdown == null) return;
        powerupDropdown.setVisible(false);
        if (powerupTextLabel != null) {
            powerupTextLabel.setVisible(false);
            powerupTextLabel.setText("");
        }
    }

    public static void showGamePowerupText(String username, String gamePrefix) {
        if (powerupTextLabel == null) return;
        String[] items = username != null ? User_Login.getInventoryDisplayForGame(username, gamePrefix) : new String[0];
        powerupTextLabel.setText(items.length > 0 ? String.join(" | ", items) : "Sin power-ups para este juego");
        powerupTextLabel.setVisible(true);
        if (powerupDropdown != null) {
            powerupDropdown.setVisible(false);
        }
    }

    public static JFrame getMainWindow() {
        if (mainWindow == null) {
            initializeWindow();
        }
        return mainWindow;
    }

    public static void closeApplication() {
        AudioManager.stopMusic();
        if (mainWindow != null) {
            mainWindow.dispose();
            mainWindow = null;
        }
    }

    public static ImageIcon loadScaledIcon(String imagePath, int width, int height) {
        File file = new File(imagePath);
        if (!file.exists()) {
            return null;
        }
        ImageIcon icon = new ImageIcon(imagePath);
        Image image = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }

    public static class BackgroundPanel extends JPanel {
        private final Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            this.backgroundImage = loadImage(imagePath);
            setLayout(null);
        }

        private Image loadImage(String imagePath) {
            File file = new File(imagePath);
            if (!file.exists()) {
                return null;
            }
            return new ImageIcon(imagePath).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static class ImageTextButton extends JButton {
        private final Image backgroundImage;
        private final Color textColor;
        private final Color bandColor;

        public ImageTextButton(String text, String imagePath, Color textColor, Color bandColor) {
            super(text);
            this.backgroundImage = loadImage(imagePath);
            this.textColor = textColor != null ? textColor : Color.WHITE;
            this.bandColor = bandColor != null ? bandColor : new Color(0, 0, 0, 170);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(this.textColor);
            setFont(new Font("Arial", Font.BOLD, 13));
        }

        private Image loadImage(String imagePath) {
            File file = new File(imagePath);
            if (!file.exists()) {
                return null;
            }
            return new ImageIcon(imagePath).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                if (backgroundImage != null) {
                    g2.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g2.setColor(new Color(40, 40, 40));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }

                int bandHeight = Math.max(28, getHeight() / 4);
                int bandY = getHeight() - bandHeight;
                g2.setColor(bandColor);
                g2.fillRect(0, bandY, getWidth(), bandHeight);

                if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 30));
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }

                g2.setColor(textColor);
                g2.setFont(getFont());
                FontMetrics metrics = g2.getFontMetrics();
                String text = getText();
                int textWidth = metrics.stringWidth(text);
                int textX = (getWidth() - textWidth) / 2;
                int textY = bandY + ((bandHeight - metrics.getHeight()) / 2) + metrics.getAscent();
                g2.drawString(text, Math.max(8, textX), textY);

                if (isBorderPainted()) {
                    g2.setColor(new Color(255, 255, 255, 120));
                    g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Game_View.initializeWindow();
            Game_View.switchView(new LoginView());
        });
}
}

