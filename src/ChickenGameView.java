import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChickenGameView implements Game_View.View {
    private JPanel panel;
    private final String username;

    private JTextField cajaApuesta;
    private JLabel lblMoney;
    private JLabel lblMult;
    private JLabel lblPath;
    private JLabel lblNext;
    private JLabel lblMessage;
    private JComboBox<String> comboHardness;

    private final PythonChickenRunner runner;

    private int currentMoney;
    private double currentMult;
    private String currentPath;
    private boolean roundActive;
    private int lastMoneyBeforeAction = 0;
    private int roundStartingMoney = 0;

    public ChickenGameView(String username) {
        this.username = username;
        this.runner = new PythonChickenRunner();

        this.currentMoney = username != null
                ? Math.max(0, User_Login.obtenerSaldo(username))
                : 0;

        this.currentMult = 1.0;
        this.currentPath = "🐔";
        this.roundActive = false;

        createPanel();
    }

    private void createPanel() {
        panel = new Game_View.BackgroundPanel("Imagenes/pollo.png");
        panel.setLayout(null);

        int topMargin = Game_View.getTopPanelHeight();

        JLabel lbl1 = new JLabel("Saldo:");
        lblMoney = new JLabel("$" + currentMoney);

        JLabel lbl2 = new JLabel("Apuesta:");
        cajaApuesta = new JTextField("10");

        JLabel lbl3 = new JLabel("Dificultad:");
        String[] dificultades = {"easy", "medium", "hard", "insane"};
        comboHardness = new JComboBox<>(dificultades);

        JLabel lbl4 = new JLabel("Multiplicador:");
        lblMult = new JLabel("1.00");

        JLabel lblChicken = new JLabel("🐔");
        lblChicken.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        lblPath = new JLabel("<html>🐔</html>");
        lblPath.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

        lblNext = new JLabel("Siguientes multiplicadores: -");
        lblNext.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

        lblMessage = new JLabel("Presiona 'Iniciar Juego' para comenzar");

        JButton botonCross = new JButton("Cross");
        JButton botonChickenedOut = new JButton("Chickened Out");
        JButton botonIniciar = new JButton("Iniciar Juego");
        JButton botonLobby = new JButton("Volver al Lobby");

        panel.add(lbl1);
        panel.add(lblMoney);
        panel.add(lbl2);
        panel.add(cajaApuesta);
        panel.add(lbl3);
        panel.add(comboHardness);
        panel.add(lbl4);
        panel.add(lblMult);
        panel.add(lblChicken);
        panel.add(lblPath);
        panel.add(lblNext);
        panel.add(lblMessage);
        panel.add(botonCross);
        panel.add(botonChickenedOut);
        panel.add(botonIniciar);
        panel.add(botonLobby);

        lbl1.setBounds(30, topMargin + 30, 80, 25);
        lblMoney.setBounds(110, topMargin + 30, 150, 25);
        lbl2.setBounds(30, topMargin + 70, 80, 25);
        cajaApuesta.setBounds(110, topMargin + 70, 150, 25);
        lbl3.setBounds(30, topMargin + 110, 80, 25);
        comboHardness.setBounds(110, topMargin + 110, 150, 25);
        lbl4.setBounds(30, topMargin + 150, 80, 25);
        lblMult.setBounds(110, topMargin + 150, 150, 25);
        lblChicken.setBounds(30, topMargin + 190, 300, 40);
        lblPath.setBounds(30, topMargin + 230, 420, 80);
        lblMessage.setBounds(30, topMargin + 300, 420, 25);
        lblNext.setBounds(30, topMargin + 330, 420, 25);
        botonCross.setBounds(30, topMargin + 360, 100, 35);
        botonChickenedOut.setBounds(140, topMargin + 360, 140, 35);
        botonIniciar.setBounds(290, topMargin + 360, 170, 35);
        botonLobby.setBounds(290, topMargin + 400, 170, 35);

        botonCross.setEnabled(false);
        botonChickenedOut.setEnabled(false);

        botonIniciar.addActionListener(e ->
                handleStartRound(botonCross, botonChickenedOut, botonIniciar)
        );

        botonCross.addActionListener(e ->
                handleAction("cross", botonCross, botonChickenedOut, botonIniciar)
        );

        botonChickenedOut.addActionListener(e ->
                handleAction("chickened_out", botonCross, botonChickenedOut, botonIniciar)
        );

        botonLobby.addActionListener(e ->
                Game_View.switchView(new LobbyView(username))
        );
    }

    private void handleStartRound(
            JButton botonCross,
            JButton botonChickenedOut,
            JButton botonIniciar
    ) {
        try {
            int bet = Integer.parseInt(cajaApuesta.getText().trim());

            if (bet <= 0) {
                JOptionPane.showMessageDialog(panel, "Apuesta inválida");
                return;
            }

            boolean usedFree = false;
            if (username != null) {
                String key = "free_chicken_" + bet;
                if (User_Login.getPowerupCount(username, key) > 0) {

                    User_Login.consumePowerup(username, key, 1);
                    usedFree = true;
                    Game_View.showGamePowerupText(username, "chicken");
                } else {

                    if (bet > currentMoney) {
                        JOptionPane.showMessageDialog(panel, "La apuesta no puede ser mayor que el saldo");
                        return;
                    }
                    currentMoney -= bet;
                    User_Login.actualizarSaldo(username, currentMoney);
                }
            } else {

                if (bet > currentMoney) {
                    JOptionPane.showMessageDialog(panel, "La apuesta no puede ser mayor que el saldo");
                    return;
                }
                currentMoney -= bet;
            }

            currentMult = 1.0;
            currentPath = "🐔";
            roundActive = true;
            roundStartingMoney = currentMoney;
            lastMoneyBeforeAction = currentMoney;

            lblMoney.setText("$" + currentMoney);
            lblMult.setText("1.00");
            lblPath.setText("<html>🐔</html>");
            lblNext.setText("Siguientes multiplicadores: listos para cruzar");
            lblMessage.setText("Ronda iniciada. Cruza o retírate." + (usedFree ? " (Usando power-up free play)" : ""));

            cajaApuesta.setEditable(false);
            comboHardness.setEnabled(false);

            botonCross.setEnabled(true);
            botonChickenedOut.setEnabled(true);
            botonIniciar.setEnabled(false);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel, "Ingrese una apuesta válida");
        }
    }

    private void handleAction(
            String action,
            JButton botonCross,
            JButton botonChickenedOut,
            JButton botonIniciar
    ) {
        if (!roundActive) {
            lblMessage.setText("Primero inicia una ronda.");
            return;
        }

        try {
            int bet = Integer.parseInt(cajaApuesta.getText().trim());
            String difficulty = (String) comboHardness.getSelectedItem();

            String output = runner.runChickenScript(
                    currentMoney,
                    bet,
                    difficulty,
                    action,
                    currentMult,
                    currentPath
            );

            System.out.println("PYTHON OUTPUT: " + output);

            roundStartingMoney = currentMoney;
            int loose = parseInt(output, "Loose");
            currentMoney = parseInt(output, "Money");
            currentMult = parseDouble(output, "Current_Mult");
            double passReward = parseDouble(output, "Pass_Reward");
            currentPath = parseString(output, "Path");

            lblMoney.setText("$" + currentMoney);
            lblMult.setText(String.format("%.2f", currentMult));
            lblPath.setText("<html>" + currentPath.replace("\n", "<br>") + "</html>");

            double next1 = currentMult * passReward;
            double next2 = next1 * passReward;
            lblNext.setText(String.format(
                    "Siguientes multiplicadores: x%.2f, x%.2f",
                    next1,
                    next2
            ));

            if (loose == 1) {
                lblMessage.setText("¡Perdiste! La apuesta quedó en el camino.");
                AudioManager.playExplode();
                endRound(botonCross, botonChickenedOut, botonIniciar);

            } else if (action.equals("chickened_out")) {
                lblMessage.setText("Cobraste tu apuesta. Ronda terminada.");

                if (username != null && currentMoney > lastMoneyBeforeAction) {
                    int gain = currentMoney - lastMoneyBeforeAction;
                    String keyX2 = "chicken_x2_next_win";
                    if (User_Login.getPowerupCount(username, keyX2) > 0) {
                        int newSaldo = currentMoney + gain;
                        User_Login.actualizarSaldo(username, newSaldo);
                        User_Login.consumePowerup(username, keyX2, 1);
                        currentMoney = newSaldo;
                        lblMoney.setText("$" + currentMoney);
                        lblMessage.setText(lblMessage.getText() + " | Power-up applied: +$" + gain);

                        Game_View.showGamePowerupText(username, "chicken");
                    }
                }
                if (currentMoney > roundStartingMoney) {
                    AudioManager.playCoin();
                }
                endRound(botonCross, botonChickenedOut, botonIniciar);

            } else {
                lblMessage.setText("Cruzaste con éxito. Puedes seguir o retirarte.");
            }

            if (username != null) {
                User_Login.actualizarSaldo(username, currentMoney);
            }

        } catch (IOException | InterruptedException ex) {
            JOptionPane.showMessageDialog(panel,
                    "Error al ejecutar Python: " + ex.getMessage());
        }
    }

    private void endRound(
            JButton botonCross,
            JButton botonChickenedOut,
            JButton botonIniciar
    ) {
        roundActive = false;

        botonCross.setEnabled(false);
        botonChickenedOut.setEnabled(false);
        botonIniciar.setEnabled(true);

        cajaApuesta.setEditable(true);
        comboHardness.setEnabled(true);
    }

    private int parseInt(String json, String key) {
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*(-?\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private double parseDouble(String json, String key) {
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*(-?\\d+\\.?\\d*)");
        Matcher m = p.matcher(json);
        return m.find() ? Double.parseDouble(m.group(1)) : 1.0;
    }

    private String parseString(String json, String key) {
        Pattern p = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*\\\"(.*?)\\\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public void onShow() {
        Game_View.hideTopPowerupDropdown();
        AudioManager.playMusic("chicken");
        if (username != null) {
            currentMoney = Math.max(0, User_Login.obtenerSaldo(username));
            lblMoney.setText("$" + currentMoney);

            Game_View.showGamePowerupText(username, "chicken");
        }
    }

    @Override
    public void onHide() {
        AudioManager.pauseMusic("chicken");
    }

    @Override
    public String getViewName() {
        return "Chicken";
    }
}
