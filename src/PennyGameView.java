import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PennyGameView implements Game_View.View {
    private JPanel panel;
    private String username;
    private JTextField cajaApuesta;
    private JComboBox<String> comboPrediccion;
    private int lastBetAmount;
    private int lastPrediction;
    private javax.swing.Timer animationTimer;
    private int pendingOutcomeDelta;

    public PennyGameView(String username) {
        this.username = username;
        createPanel();
    }

    private void createPanel() {
        if (panel == null) {
            panel = new Game_View.BackgroundPanel("Imagenes/penny.png");
        } else {
            panel.removeAll();
        }
        panel.setLayout(null);

        int topMargin = Game_View.getTopPanelHeight();
        int saldo = username != null ? Math.max(0, User_Login.obtenerSaldo(username)) : 0;

        // Title
        JLabel lblTitle = new JLabel("🪙 MONEDA 🪙");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(new Color(35, 35, 35));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 800, 35);
        panel.add(lblTitle);

        JLabel lbl1 = new JLabel("Saldo:");
        lbl1.setFont(new Font("Arial", Font.BOLD, 12));
        lbl1.setForeground(new Color(35, 35, 35));
        JLabel lblSaldo = new JLabel("$" + saldo);
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 12));
        lblSaldo.setForeground(new Color(35, 35, 35));

        JLabel lbl2 = new JLabel("Apuesta:");
        lbl2.setFont(new Font("Arial", Font.BOLD, 12));
        lbl2.setForeground(new Color(35, 35, 35));
        cajaApuesta = new JTextField();
        cajaApuesta.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel lbl3 = new JLabel("Predicción:");
        lbl3.setFont(new Font("Arial", Font.BOLD, 12));
        lbl3.setForeground(new Color(35, 35, 35));
        comboPrediccion = new JComboBox<>(new String[]{"Cara", "Sello"});
        comboPrediccion.setFont(new Font("Arial", Font.PLAIN, 12));
        comboPrediccion.setBackground(Color.WHITE);
        comboPrediccion.setToolTipText("Selecciona Cara o Sello");

        JButton btnJugar = new JButton("🪙 Lanzar");
        btnJugar.setFont(new Font("Arial", Font.BOLD, 13));
        btnJugar.setBackground(new Color(210, 180, 140)); // Tan
        btnJugar.setForeground(Color.WHITE);
        btnJugar.setFocusPainted(false);

        JButton btnLobby = new JButton("Volver al Lobby");
        btnLobby.setFont(new Font("Arial", Font.BOLD, 12));
        btnLobby.setBackground(new Color(70, 70, 70));
        btnLobby.setForeground(Color.WHITE);
        btnLobby.setFocusPainted(false);

        panel.add(lblTitle);
        panel.add(lbl1);
        panel.add(lblSaldo);
        panel.add(lbl2);
        panel.add(cajaApuesta);
        panel.add(lbl3);
        panel.add(comboPrediccion);
        panel.add(btnJugar);
        panel.add(btnLobby);

        lblTitle.setBounds(0, topMargin + 10, 800, 35);
        lbl1.setBounds(30, topMargin + 60, 80, 25);
        lblSaldo.setBounds(110, topMargin + 60, 150, 25);
        lbl2.setBounds(30, topMargin + 100, 80, 25);
        cajaApuesta.setBounds(110, topMargin + 100, 150, 25);
        lbl3.setBounds(30, topMargin + 140, 80, 25);
        comboPrediccion.setBounds(110, topMargin + 140, 150, 25);
        btnJugar.setBounds(80, topMargin + 190, 150, 40);
        btnLobby.setBounds(80, topMargin + 240, 150, 35);

        btnJugar.addActionListener(e -> handlePlayPenny(saldo));
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));
        panel.revalidate();
        panel.repaint();
    }

    private void handlePlayPenny(int saldo) {
        try {
            int bet = Integer.parseInt(cajaApuesta.getText());
            int prediction = convertPrediction((String) comboPrediccion.getSelectedItem());

            if (bet <= 0 || bet > saldo) {
                JOptionPane.showMessageDialog(panel, "Apuesta inválida", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            PythonPennyRunner runner = new PythonPennyRunner();
            AudioManager.playRollDiceLoop();
            String output = runner.runPennyScript(saldo, bet, prediction);
            lastBetAmount = bet;
            lastPrediction = prediction;

            int moneyOut = parseInt(output, "Money");
            int result = parseInt(output, "Result");
            int multiplier = parseInt(output, "Multiplier");

            int newMoney = moneyOut;
            if (username != null) {
                String consumedKey = null;
                String keyX2 = "penny_x2_next_win";
                if (moneyOut > saldo && User_Login.getPowerupCount(username, keyX2) > 0) {
                    int gain = moneyOut - saldo;
                    newMoney += gain;
                    User_Login.consumePowerup(username, keyX2, 1);
                    consumedKey = keyX2;
                }
                String freeKey = "free_penny_" + bet;
                if (User_Login.getPowerupCount(username, freeKey) > 0) {
                    newMoney += bet;
                    User_Login.consumePowerup(username, freeKey, 1);
                    consumedKey = freeKey; // prefer freeKey if used
                }
                User_Login.actualizarSaldo(username, newMoney);
                Game_View.updatePowerupDropdown(username, consumedKey);
                Game_View.showGamePowerupText(username, "penny");
                pendingOutcomeDelta = newMoney - saldo;
            }

            showResults(saldo, bet, prediction, result, multiplier, newMoney);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel, "Ingresa números válidos", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException | InterruptedException ex) {
            AudioManager.stopRollDiceLoop();
            JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResults(int startingSaldo, int bet, int prediction, int result, int multiplier, int finalMoney) {
        panel.removeAll();

        int topMargin = Game_View.getTopPanelHeight();

        JLabel lblTitle = new JLabel("🪙 RESULTADO 🪙");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 800, 30);

        JLabel lblSpinning = new JLabel("Lanzando la moneda...");
        lblSpinning.setFont(new Font("Arial", Font.BOLD, 14));
        lblSpinning.setBounds(30, topMargin + 60, 400, 25);

        JLabel lblApuesta = new JLabel("Apuesta: $" + bet);
        lblApuesta.setBounds(30, topMargin + 100, 300, 25);

        JLabel lblGanancia = new JLabel("Ganancia: calculando...");
        lblGanancia.setBounds(30, topMargin + 130, 300, 25);

        JLabel lblSaldo = new JLabel("Saldo: actualizando...");
        lblSaldo.setBounds(30, topMargin + 160, 300, 25);

        JLabel lblResultado = new JLabel("Resultado: --");
        lblResultado.setBounds(30, topMargin + 190, 300, 25);

        JButton btnPlayAgain = new JButton("Jugar de Nuevo");
        JButton btnLobby = new JButton("Volver al Lobby");
        JButton btnRepeatBet = new JButton("Repetir apuesta");

        btnPlayAgain.setBounds(30, topMargin + 230, 150, 30);
        btnRepeatBet.setBounds(200, topMargin + 230, 150, 30);
        btnLobby.setBounds(370, topMargin + 230, 150, 30);

        panel.add(lblTitle);
        panel.add(lblSpinning);
        panel.add(lblApuesta);
        panel.add(lblGanancia);
        panel.add(lblSaldo);
        panel.add(lblResultado);
        panel.add(btnPlayAgain);
        panel.add(btnRepeatBet);
        panel.add(btnLobby);

        final int animationSteps = 30;
        final int[] tick = {0};
        animationTimer = new javax.swing.Timer(60, null);
        animationTimer.addActionListener(e -> {
            if (tick[0] < animationSteps) {
                boolean candidate = Math.random() > 0.5;
                lblSpinning.setText("Lanzando... " + (candidate ? "Cara 🪙" : "Sello 🪙"));
                lblGanancia.setText("Ganancia: calculando...");
                lblSaldo.setText("Saldo: actualizando...");
                tick[0]++;
            } else {
                animationTimer.stop();
                AudioManager.stopRollDiceLoop();
                boolean won = multiplier > 0;
                lblSpinning.setText("Resultado:");
                lblResultado.setText("Resultado: " + (result == 1 ? "Cara 🪙" : "Sello 🪙"));
                lblGanancia.setText("Ganancia: $" + (won ? bet * multiplier : 0));
                lblSaldo.setText("Saldo: $" + finalMoney);
                lblGanancia.setForeground(won ? Color.GREEN : Color.RED);
                AudioManager.playOutcomeSfx("penny", pendingOutcomeDelta);
                btnPlayAgain.setEnabled(true);
                btnRepeatBet.setEnabled(true);
            }
        });

        btnPlayAgain.setEnabled(false);
        btnRepeatBet.setEnabled(false);
        animationTimer.start();

        btnRepeatBet.addActionListener(e -> repeatPennyBet());
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));
        btnPlayAgain.addActionListener(e -> {
            if (animationTimer != null) {
                animationTimer.stop();
            }
            AudioManager.stopRollDiceLoop();
            createPanel();
            cajaApuesta.setText("");
            comboPrediccion.setSelectedIndex(0);
            cajaApuesta.requestFocus();
        });

        panel.revalidate();
        panel.repaint();
    }

    private void repeatPennyBet() {
        if (lastBetAmount <= 0) {
            JOptionPane.showMessageDialog(panel, "No hay apuesta previa para repetir.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int currentSaldo = username != null ? Math.max(0, User_Login.obtenerSaldo(username)) : 0;
        if (lastBetAmount > currentSaldo) {
            JOptionPane.showMessageDialog(panel, "Saldo insuficiente para repetir la apuesta.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        createPanel();
        cajaApuesta.setText(String.valueOf(lastBetAmount));
        comboPrediccion.setSelectedIndex(lastPrediction == 1 ? 0 : 1);
        handlePlayPenny(currentSaldo);
    }

    private int convertPrediction(String predictionLabel) {
        return "Cara".equals(predictionLabel) ? 1 : 2;
    }

    private int parseInt(String json, String key) throws IllegalArgumentException {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) return Integer.parseInt(m.group(1));
        throw new IllegalArgumentException("Key not found: " + key);
    }

    @Override
    public JPanel getPanel() { return panel; }
    @Override
    public void onShow() {
        AudioManager.playMusic("penny");
        Game_View.showGamePowerupText(username, "penny");
        cajaApuesta.requestFocus();
    }
    @Override
    public void onHide() {
        AudioManager.pauseMusic("penny");
        AudioManager.stopRollDiceLoop();
        if (animationTimer != null) {
            animationTimer.stop();
        }
        pendingOutcomeDelta = 0;
    }
    @Override
    public String getViewName() { return "Penny"; }
}
