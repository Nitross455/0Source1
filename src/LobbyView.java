import javax.swing.*;
import java.awt.*;
//import java.awt.event.*;


public class LobbyView implements Game_View.View {
    private JPanel panel;
    private String username;
    //private JLabel lblSaldo;

    public LobbyView(String username) {
        this.username = username;
        createPanel();
    }

    private void createPanel() {
        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255)); // Alice blue background

        int topMargin = Game_View.getTopPanelHeight();

        JLabel lblWelcome = new JLabel("🎰 Bienvenido, " + username + " 🎰");
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 18));
        lblWelcome.setForeground(new Color(25, 25, 112));
        lblWelcome.setBounds(20, topMargin + 10, 600, 35);
        panel.add(lblWelcome);

        JLabel lblSaldo = new JLabel("Saldo: 💰 $" + User_Login.obtenerSaldo(username));
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 14));
        lblSaldo.setForeground(new Color(34, 139, 34));
        lblSaldo.setBounds(20, topMargin + 45, 300, 25);
        panel.add(lblSaldo);

        // Game buttons with image-backed styling
        JButton btnDice = createImageButton("Dados", "Imagenes/dices.png", new Color(20, 20, 60), new Color(255, 255, 255, 165));
        JButton btnPenny = createImageButton("Penny", "Imagenes/penny.png", new Color(10, 60, 10), new Color(255, 255, 255, 165));
        JButton btnSlot = createImageButton("Slots", "Imagenes/slots.png", Color.WHITE, new Color(0, 0, 0, 180));
        JButton btnBlackjack = createImageButton("Blackjack", "Imagenes/blackjack.png", new Color(255, 215, 0), new Color(0, 0, 0, 180));
        JButton btnGacha = createImageButton("Gacha", "Imagenes/gacha image.jpeg", Color.WHITE, new Color(0, 0, 0, 180));
        JButton btnChicken = createImageButton("Chicken", "Imagenes/pollo.png", new Color(90, 0, 0), new Color(255, 255, 255, 165));
        JButton btnMinesweeper = createImageButton("Mines", "Imagenes/mine.png", Color.BLACK, new Color(255, 255, 255, 165));
        JButton btnRoulette = createImageButton("Ruleta", "Imagenes/ruleta.png", Color.WHITE, new Color(0, 0, 0, 180));
        JButton btnLogout = createStyledButton("🚪 Cerrar sesión");

        // Layout buttons in a grid
        btnDice.setBounds(20, topMargin + 75, 175, 125);
        btnPenny.setBounds(210, topMargin + 75, 175, 125);
        btnSlot.setBounds(400, topMargin + 75, 175, 125);
        btnBlackjack.setBounds(590, topMargin + 75, 175, 125);
        btnGacha.setBounds(20, topMargin + 215, 175, 125);
        btnChicken.setBounds(210, topMargin + 215, 175, 125);
        btnMinesweeper.setBounds(400, topMargin + 215, 175, 125);
        btnRoulette.setBounds(590, topMargin + 215, 175, 125);
        btnLogout.setBounds(260, topMargin + 360, 240, 45);

        panel.add(btnDice);
        panel.add(btnPenny);
        panel.add(btnSlot);
        panel.add(btnBlackjack);
        panel.add(btnGacha);
        panel.add(btnChicken);
        panel.add(btnMinesweeper);
        panel.add(btnRoulette);
        panel.add(btnLogout);

        btnDice.addActionListener(e -> switchToGame(new DiceGameView(username)));
        btnPenny.addActionListener(e -> switchToGame(new PennyGameView(username)));
        btnSlot.addActionListener(e -> switchToGame(new SlotGameView(username)));
        btnBlackjack.addActionListener(e -> switchToGame(new BlackjackGameView(username)));
        btnGacha.addActionListener(e -> openGachaDialog());
        btnChicken.addActionListener(e -> switchToGame(new ChickenGameView(username)));
        btnMinesweeper.addActionListener(e -> switchToGame(new MinesweeperGameView(username)));
        btnRoulette.addActionListener(e -> switchToGame(new RouletteGameView(username)));
        btnLogout.addActionListener(e -> logout());
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setBackground(new Color(70, 130, 180)); // Steel blue
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        return btn;
    }

    private JButton createImageButton(String text, String imagePath, Color textColor, Color bandColor) {
        Game_View.ImageTextButton btn = new Game_View.ImageTextButton(text, imagePath, textColor, bandColor);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 120), 2));
        return btn;
    }

    private void switchToGame(Game_View.View gameView) {
        Game_View.switchView(gameView);
    }

    private void openGachaDialog() {

        new Gacha(username).crearVentana();
    }

    private void logout() {
        // Return to login screen
        Game_View.switchView(new LoginView());
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public void onShow() {
        AudioManager.playMusic("lobby");

        Game_View.showLobbyPowerupDropdown(username);

        java.util.List<Component> components = java.util.Arrays.asList(panel.getComponents());
        for (Component comp : components) {
            if (comp instanceof JLabel && ((JLabel) comp).getText().contains("Bienvenido")) {
                ((JLabel) comp).setText("Bienvenido, " + username + " - Saldo: $" + User_Login.obtenerSaldo(username));
                break;
            }
        }
    }

    @Override
    public void onHide() {
        AudioManager.pauseMusic("lobby");
    }

    @Override
    public String getViewName() {
        return "Lobby - " + username;
    }
}
