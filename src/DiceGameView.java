import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DiceGameView implements Game_View.View {
    private JPanel panel;
    private String username;
    private JPanel inputPanel;
    private JPanel resultsPanel;
    private javax.swing.Timer animationTimer;

    private JTextField cajaApuesta;
    private JSlider sliderPrediccion;
    private JLabel lblPrediccionValor;
    private JTextArea areaLeyendaPrediccion;
    private JTextArea areaErrores;
    private int lastBetAmount;
    private int lastPrediction;
    private int pendingOutcomeDelta;

    public DiceGameView(String username) {
        this.username = username;
        createPanel();
    }

    private void createPanel() {
        if (panel == null) {
            panel = new Game_View.BackgroundPanel("Imagenes/dices.png");
        } else {
            panel.removeAll();
        }
        panel.setLayout(null);

        int topMargin = Game_View.getTopPanelHeight();
        int saldo = username != null ? Math.max(0, User_Login.obtenerSaldo(username)) : 0;

        JLabel lblTitle = new JLabel("🎲 DADOS 🎲");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(new Color(50, 0, 0));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 800, 35);
        panel.add(lblTitle);

        JLabel lbl1 = new JLabel("Saldo:");
        lbl1.setFont(new Font("Arial", Font.BOLD, 12));
        lbl1.setForeground(new Color(40, 0, 0));
        JLabel lblSaldo = new JLabel("$" + saldo);
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 12));
        lblSaldo.setForeground(new Color(25, 25, 25));

        JLabel lbl2 = new JLabel("Apuesta:");
        lbl2.setFont(new Font("Arial", Font.BOLD, 12));
        lbl2.setForeground(new Color(40, 0, 0));
        cajaApuesta = new JTextField();
        cajaApuesta.setFont(new Font("Arial", Font.PLAIN, 12));

        JLabel lbl3 = new JLabel("Predicción (2-12):");
        lbl3.setFont(new Font("Arial", Font.BOLD, 12));
        lbl3.setForeground(new Color(40, 0, 0));

        sliderPrediccion = new JSlider(2, 12, 7);
        sliderPrediccion.setPaintTicks(true);
        sliderPrediccion.setPaintLabels(true);
        sliderPrediccion.setMajorTickSpacing(1);
        sliderPrediccion.setMinorTickSpacing(1);
        sliderPrediccion.setBackground(new Color(240, 248, 255));

        lblPrediccionValor = new JLabel("Valor actual: 7");
        lblPrediccionValor.setFont(new Font("Arial", Font.BOLD, 12));
        lblPrediccionValor.setForeground(new Color(40, 0, 0));

        areaLeyendaPrediccion = new JTextArea(
            "Leyenda:\n" +
            "2 = mínimo\n" +
            "3\n" +
            "4\n" +
            "5\n" +
            "6\n" +
            "7 = centro\n" +
            "8\n" +
            "9\n" +
            "10\n" +
            "11\n" +
            "12 = máximo"
        );
        areaLeyendaPrediccion.setEditable(false);
        areaLeyendaPrediccion.setFocusable(false);
        areaLeyendaPrediccion.setOpaque(false);
        areaLeyendaPrediccion.setFont(new Font("Arial", Font.PLAIN, 11));
        areaLeyendaPrediccion.setForeground(new Color(40, 0, 0));

        areaErrores = new JTextArea();
        areaErrores.setEditable(false);
        areaErrores.setLineWrap(true);
        areaErrores.setWrapStyleWord(true);
        areaErrores.setVisible(false);
        areaErrores.setFont(new Font("Arial", Font.PLAIN, 11));
        areaErrores.setBackground(new Color(255, 200, 200));

        JButton btnJugar = new JButton("🎲 Jugar");
        btnJugar.setFont(new Font("Arial", Font.BOLD, 13));
        btnJugar.setBackground(new Color(220, 20, 60)); // Crimson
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
        panel.add(sliderPrediccion);
        panel.add(lblPrediccionValor);
        panel.add(areaLeyendaPrediccion);
        panel.add(areaErrores);
        panel.add(btnJugar);
        panel.add(btnLobby);

        lbl1.setBounds(30, topMargin + 60, 80, 25);
        lblSaldo.setBounds(110, topMargin + 60, 150, 25);
        lbl2.setBounds(30, topMargin + 100, 80, 25);
        cajaApuesta.setBounds(110, topMargin + 100, 150, 25);
        lbl3.setBounds(30, topMargin + 140, 140, 25);
        sliderPrediccion.setBounds(30, topMargin + 170, 260, 70);
        lblPrediccionValor.setBounds(300, topMargin + 180, 180, 25);
        areaLeyendaPrediccion.setBounds(500, topMargin + 120, 180, 170);
        sliderPrediccion.addChangeListener(e -> lblPrediccionValor.setText("Valor actual: " + sliderPrediccion.getValue()));

        btnJugar.addActionListener(e -> handlePlayDice(saldo));
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));

        btnJugar.setBounds(30, topMargin + 260, 140, 40);
        btnLobby.setBounds(190, topMargin + 260, 140, 40);

        inputPanel = panel;

        panel.revalidate();
        panel.repaint();
    }

    private JPanel createInputPanel() {
        return panel;
    }

    private void handlePlayDice(int saldo) {
        int prediction = sliderPrediccion.getValue();
        lastPrediction = prediction;
        List<String> errors = validarInputs(cajaApuesta.getText(), prediction, saldo);

        if (!errors.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String err : errors) {
                sb.append(err).append("\n");
            }
            areaErrores.setText(sb.toString());
            areaErrores.setVisible(true);
            return;
        }

        int bet = Integer.parseInt(cajaApuesta.getText());
        lastBetAmount = bet;
        AudioManager.playRollDiceLoop();

        PythonDicesRunner runner = new PythonDicesRunner();
        try {
            String output = runner.runDicesScript(saldo, bet, prediction);

            int moneyOut = parseInt(output, "Money");
            int newMoney = moneyOut;
            int dice1 = parseInt(output, "Dice_1");
            int dice2 = parseInt(output, "Dice_2");
            int result = parseInt(output, "Result");
            int multiplier = parseInt(output, "Multiplier");

            if (username != null) {
                String consumedKey = null;
                String keyX2 = "dice_x2_next_win";
                if (moneyOut > saldo && User_Login.getPowerupCount(username, keyX2) > 0) {
                    int gain = moneyOut - saldo;
                    newMoney += gain;
                    User_Login.consumePowerup(username, keyX2, 1);
                    consumedKey = keyX2;
                }
                String freeKey = "free_dice_" + bet;
                if (User_Login.getPowerupCount(username, freeKey) > 0) {
                    newMoney += bet;
                    User_Login.consumePowerup(username, freeKey, 1);
                    consumedKey = freeKey;
                }
                User_Login.actualizarSaldo(username, newMoney);
                Game_View.updatePowerupDropdown(username, consumedKey);
                Game_View.showGamePowerupText(username, "dice");
                pendingOutcomeDelta = newMoney - saldo;
            }

            showResults(saldo, bet, prediction, dice1, dice2, result, multiplier, newMoney);

        } catch (IOException | InterruptedException ex) {
            AudioManager.stopRollDiceLoop();
            JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResults(int startingSaldo, int bet, int prediction, int dice1, int dice2, int result, int multiplier, int finalMoney) {

        panel.removeAll();

        int topMargin = Game_View.getTopPanelHeight();

        JLabel lblTitle = new JLabel("🎲 RESULTADO 🎲");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 800, 30);

        JLabel lblApuesta = new JLabel("Apuesta: $" + bet);
        lblApuesta.setBounds(30, topMargin + 60, 300, 25);

        JLabel lblSpinning = new JLabel("Lanzando dados...");
        lblSpinning.setFont(new Font("Arial", Font.BOLD, 14));
        lblSpinning.setBounds(30, topMargin + 90, 300, 25);

        JLabel lblDiceFaces = new JLabel("Dado 1: -    Dado 2: -");
        lblDiceFaces.setFont(new Font("Arial", Font.PLAIN, 16));
        lblDiceFaces.setBounds(30, topMargin + 120, 400, 30);

        JLabel lblGanancia = new JLabel("Ganancia: calculando...");
        lblGanancia.setBounds(30, topMargin + 160, 300, 25);

        JLabel lblSaldo = new JLabel("Saldo: actualizando...");
        lblSaldo.setBounds(30, topMargin + 190, 300, 25);

        JLabel lblResultado = new JLabel("Resultado: --");
        lblResultado.setBounds(30, topMargin + 220, 400, 25);

        JButton btnPlayAgain = new JButton("Jugar de Nuevo");
        JButton btnLobby = new JButton("Volver al Lobby");
        JButton btnRepeatBet = new JButton("Repetir apuesta");

        btnPlayAgain.setBounds(30, topMargin + 260, 150, 30);
        btnRepeatBet.setBounds(200, topMargin + 260, 150, 30);
        btnLobby.setBounds(370, topMargin + 260, 150, 30);

        panel.add(lblTitle);
        panel.add(lblApuesta);
        panel.add(lblSpinning);
        panel.add(lblDiceFaces);
        panel.add(lblGanancia);
        panel.add(lblSaldo);
        panel.add(lblResultado);
        panel.add(btnPlayAgain);
        panel.add(btnRepeatBet);
        panel.add(btnLobby);

        final int animationSteps = 30;
        final int[] tick = {0};
        animationTimer = new javax.swing.Timer(50, null);
        animationTimer.addActionListener(e -> {
            if (tick[0] < animationSteps) {
                int d1 = 1 + (int)(Math.random() * 6);
                int d2 = 1 + (int)(Math.random() * 6);
                lblDiceFaces.setText("Dado 1: " + d1 + "    Dado 2: " + d2);
                lblGanancia.setText("Ganancia: calculando...");
                lblSaldo.setText("Saldo: actualizando...");
                tick[0]++;
            } else {
                animationTimer.stop();
                AudioManager.stopRollDiceLoop();
                lblSpinning.setText("Resultado:");
                lblDiceFaces.setText("Dado 1: " + dice1 + "    Dado 2: " + dice2);
                boolean won = multiplier > 0;
                lblGanancia.setText("Ganancia: $" + (won ? bet * multiplier : 0));
                lblSaldo.setText("Saldo: $" + finalMoney);
                lblGanancia.setForeground(won ? Color.GREEN : Color.RED);
                AudioManager.playOutcomeSfx("dice", pendingOutcomeDelta);
                lblResultado.setText(won ? "¡Ganaste! Multiplicador: " + multiplier : "Perdiste. Mejor suerte la próxima.");
                btnPlayAgain.setEnabled(true);
                btnRepeatBet.setEnabled(true);
            }
        });

        btnPlayAgain.setEnabled(false);
        btnRepeatBet.setEnabled(false);
        animationTimer.start();

        btnRepeatBet.addActionListener(e -> repeatDiceBet());
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));
        btnPlayAgain.addActionListener(e -> {
            if (animationTimer != null) {
                animationTimer.stop();
            }
            AudioManager.stopRollDiceLoop();
            createPanel();
            cajaApuesta.setText("");
            sliderPrediccion.setValue(7);
            lblPrediccionValor.setText("Valor actual: 7");
            cajaApuesta.requestFocus();
        });

        panel.revalidate();
        panel.repaint();
    }

    private List<String> validarInputs(String apuestaStr, int prediccion, int saldo) {
        List<String> errors = new ArrayList<>();
        int errorCode = 1;

        try {
            int apuesta = Integer.parseInt(apuestaStr);
            if (apuesta <= 0) {
                errors.add("Error code (" + errorCode + "): apuesta no puede ser negativa o cero.");
                errorCode++;
            } else if (apuesta > saldo) {
                errors.add("Error code (" + errorCode + "): no tienes suficiente dinero.");
                errorCode++;
            }
        } catch (NumberFormatException e) {
            errors.add("Error code (" + errorCode + "): apuesta debe ser un número entero.");
            errorCode++;
        }

        if (prediccion < 2 || prediccion > 12) {
            errors.add("Error code (" + errorCode + "): predicción debe estar entre 2 y 12.");
            errorCode++;
        }

        return errors;
    }

    private void repeatDiceBet() {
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
        sliderPrediccion.setValue(lastPrediction);
        lblPrediccionValor.setText("Valor actual: " + lastPrediction);
        handlePlayDice(currentSaldo);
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
        AudioManager.playMusic("dice");
        Game_View.showGamePowerupText(username, "dice");
        cajaApuesta.requestFocus();
    }

    @Override
    public void onHide() {
        AudioManager.pauseMusic("dice");
        AudioManager.stopRollDiceLoop();
        if (animationTimer != null) {
            animationTimer.stop();
        }
        pendingOutcomeDelta = 0;
    }

    @Override
    public String getViewName() { return "Dice"; }
}
