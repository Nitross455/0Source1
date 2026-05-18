import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RouletteGameView implements Game_View.View {
    private JPanel panel;
    private String username;
    private JComboBox<String> comboBetType;
    private JComboBox<String> comboSelection;
    private JTextField cajaApuesta;
    private JLabel lblSaldo;
    private JLabel lblInfo;
    
    private PythonRouletteRunner runner;
    private int currentMoney;
    private int lastBetAmount;
    private String lastBetTypeDisplay;
    private String lastSelectionDisplay;
    private int lastActionBet;
    private javax.swing.Timer animationTimer;
    private int pendingOutcomeDelta;

    public RouletteGameView(String username) {
        this.username = username;
        this.currentMoney = username != null ? User_Login.obtenerSaldo(username) : 0;
        runner = new PythonRouletteRunner();
        createPanel();
    }

    private void createPanel() {
        if (panel == null) {
            panel = new Game_View.BackgroundPanel("Imagenes/ruleta.png");
        } else {
            panel.removeAll();
        }
        panel.setLayout(null);

        int topMargin = Game_View.getTopPanelHeight();
        currentMoney = username != null ? User_Login.obtenerSaldo(username) : 0;

        JLabel lblTitle = new JLabel("🎰 RULETA 🎰");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 800, 35);
        panel.add(lblTitle);

        JLabel lbl1 = new JLabel("Saldo:");
        lbl1.setForeground(Color.WHITE);
        lbl1.setFont(new Font("Arial", Font.BOLD, 12));
        lblSaldo = new JLabel(String.valueOf(currentMoney));
        lblSaldo.setForeground(Color.YELLOW);
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel lblBetType = new JLabel("Tipo de Apuesta:");
        lblBetType.setForeground(Color.WHITE);
        lblBetType.setFont(new Font("Arial", Font.BOLD, 12));
        comboBetType = new JComboBox<>(new String[]{"Número", "Color", "Docena", "Par/Impar", "Mitad"});
        comboBetType.setBackground(Color.WHITE);
        comboBetType.setForeground(Color.BLACK);

        JLabel lblSelection = new JLabel("Selecciona:");
        lblSelection.setForeground(Color.WHITE);
        lblSelection.setFont(new Font("Arial", Font.BOLD, 12));
        comboSelection = new JComboBox<>();
        comboSelection.setBackground(Color.WHITE);
        comboSelection.setForeground(Color.BLACK);

        JLabel lbl2 = new JLabel("Apuesta:");
        lbl2.setForeground(Color.WHITE);
        lbl2.setFont(new Font("Arial", Font.BOLD, 12));
        cajaApuesta = new JTextField();
        cajaApuesta.setBackground(Color.WHITE);
        cajaApuesta.setForeground(Color.BLACK);

        lblInfo = new JLabel("Elige tipo de apuesta para ver opciones disponibles");
        lblInfo.setForeground(Color.LIGHT_GRAY);
        lblInfo.setFont(new Font("Arial", Font.ITALIC, 11));

        JButton btnJugar = new JButton("🎲 GIRAR 🎲");
        btnJugar.setBackground(new Color(255, 165, 0));
        btnJugar.setForeground(Color.WHITE);
        btnJugar.setFont(new Font("Arial", Font.BOLD, 14));
        
        JButton btnLobby = new JButton("Volver al Lobby");
        btnLobby.setBackground(new Color(70, 70, 70));
        btnLobby.setForeground(Color.WHITE);
        btnLobby.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(lbl1);
        panel.add(lblSaldo);
        panel.add(lblBetType);
        panel.add(comboBetType);
        panel.add(lblSelection);
        panel.add(comboSelection);
        panel.add(lbl2);
        panel.add(cajaApuesta);
        panel.add(lblInfo);
        panel.add(btnJugar);
        panel.add(btnLobby);

        lbl1.setBounds(30, topMargin + 60, 80, 25);
        lblSaldo.setBounds(110, topMargin + 60, 150, 25);
        lblBetType.setBounds(30, topMargin + 100, 120, 25);
        comboBetType.setBounds(160, topMargin + 100, 200, 25);
        lblSelection.setBounds(30, topMargin + 140, 120, 25);
        comboSelection.setBounds(160, topMargin + 140, 200, 25);
        lbl2.setBounds(30, topMargin + 180, 120, 25);
        cajaApuesta.setBounds(160, topMargin + 180, 200, 25);
        lblInfo.setBounds(30, topMargin + 220, 400, 25);
        btnJugar.setBounds(80, topMargin + 280, 180, 40);
        btnLobby.setBounds(80, topMargin + 330, 180, 35);

        comboBetType.addActionListener(e -> updateSelectionOptions());
        updateSelectionOptions();

        btnJugar.addActionListener(e -> handlePlayRoulette());
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));
    }

    private void updateSelectionOptions() {
        String selectedType = (String) comboBetType.getSelectedItem();
        comboSelection.removeAllItems();

        switch (selectedType) {
            case "Número":
                lblInfo.setText("Apuesta a un número del 0 al 36 (pago 35:1)");
                for (int i = 0; i <= 36; i++) {
                    comboSelection.addItem(String.valueOf(i));
                }
                break;
            case "Color":
                lblInfo.setText("Negro: ■ (pago 2:1) | Rojo: ▢ (pago 2:1)");
                comboSelection.addItem("Negro (■)");
                comboSelection.addItem("Rojo (▢)");
                break;
            case "Docena":
                lblInfo.setText("1-12 | 13-24 | 25-36 (pago 3:1)");
                comboSelection.addItem("1-12");
                comboSelection.addItem("13-24");
                comboSelection.addItem("25-36");
                break;
            case "Par/Impar":
                lblInfo.setText("Par o Impar (pago 2:1)");
                comboSelection.addItem("Impar");
                comboSelection.addItem("Par");
                break;
            case "Mitad":
                lblInfo.setText("1-18 o 19-36 (pago 2:1)");
                comboSelection.addItem("1-18");
                comboSelection.addItem("19-36");
                break;
        }
    }

    private void handlePlayRoulette() {
        try {
            int bet = Integer.parseInt(cajaApuesta.getText());
            if (bet <= 0 || bet > currentMoney) {
                JOptionPane.showMessageDialog(panel, "Apuesta inválida. Máximo: " + currentMoney, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String betType = convertBetType((String) comboBetType.getSelectedItem());
            int actionBet = convertSelection((String) comboSelection.getSelectedItem(), (String) comboBetType.getSelectedItem());
            lastBetAmount = bet;
            lastBetTypeDisplay = (String) comboBetType.getSelectedItem();
            lastSelectionDisplay = (String) comboSelection.getSelectedItem();
            lastActionBet = actionBet;

            AudioManager.playRollDiceLoop();
            String output = runner.runRouletteScript(currentMoney, bet, betType, actionBet);

            boolean won = parseBoolean(output, "Win");
            int multiplier = parseInt(output, "Multiplier");
            int number = parseInt(output, "Roulette_Num");
            String colorName = parseString(output, "Roulette_Char");
            int newMoney = parseInt(output, "Money");

            String consumedKey = null;
            if (username != null) {
                if (won) {
                    String keyX2 = "roulette_x2_next_win";
                    if (User_Login.getPowerupCount(username, keyX2) > 0) {
                        int gain = multiplier * bet;
                        newMoney += gain;
                        User_Login.consumePowerup(username, keyX2, 1);
                        consumedKey = keyX2;
                    }
                }
                String freeKey = "free_roulette_" + bet;
                if (User_Login.getPowerupCount(username, freeKey) > 0) {
                    newMoney += bet; // refund bet
                    User_Login.consumePowerup(username, freeKey, 1);
                    consumedKey = freeKey;
                }

                User_Login.actualizarSaldo(username, newMoney);
                Game_View.updatePowerupDropdown(username, consumedKey);
                Game_View.showGamePowerupText(username, "roulette");
                pendingOutcomeDelta = newMoney - currentMoney;
            }

            showResults(number, colorName, bet, won, multiplier, newMoney);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel, "Ingresa una apuesta válida", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            AudioManager.stopRollDiceLoop();
            JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResults(int number, String colorName, int bet, boolean won, int multiplier, int finalMoney) {
        panel.removeAll();

        int topMargin = Game_View.getTopPanelHeight();

        JLabel lblTitle = new JLabel("🎰 RESULTADO 🎰");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBackground(new Color(34, 139, 34));
        lblTitle.setOpaque(true);
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 960, 45);

        JLabel lblSpinning = new JLabel("Girando la ruleta...");
        lblSpinning.setForeground(Color.WHITE);
        lblSpinning.setFont(new Font("Arial", Font.BOLD, 22));
        lblSpinning.setBounds(50, topMargin + 70, 860, 40);

        JLabel resNumber = new JLabel("Número: --");
        resNumber.setForeground(Color.YELLOW);
        resNumber.setFont(new Font("Arial", Font.BOLD, 18));
        resNumber.setBounds(50, topMargin + 125, 500, 30);

        JLabel resColor = new JLabel("Color: --");
        resColor.setForeground(Color.WHITE);
        resColor.setFont(new Font("Arial", Font.BOLD, 18));
        resColor.setBounds(50, topMargin + 160, 500, 30);

        JLabel resBet = new JLabel("Apuesta: $" + bet);
        resBet.setForeground(Color.WHITE);
        resBet.setFont(new Font("Arial", Font.BOLD, 16));
        resBet.setBounds(50, topMargin + 200, 500, 30);

        JLabel resGain = new JLabel("Ganancia: calculando premio...");
        resGain.setForeground(Color.GREEN);
        resGain.setFont(new Font("Arial", Font.BOLD, 16));
        resGain.setBounds(50, topMargin + 235, 500, 30);

        JLabel resSaldo = new JLabel("Saldo: actualizando saldo...");
        resSaldo.setForeground(Color.YELLOW);
        resSaldo.setFont(new Font("Arial", Font.BOLD, 18));
        resSaldo.setBounds(50, topMargin + 270, 500, 30);

        JLabel textoExtra = new JLabel("Espere...");
        textoExtra.setForeground(Color.LIGHT_GRAY);
        textoExtra.setFont(new Font("Arial", Font.BOLD, 18));
        textoExtra.setBounds(50, topMargin + 305, 700, 35);

        JButton btnPlayAgain = new JButton("Jugar de Nuevo");
        btnPlayAgain.setBackground(new Color(255, 165, 0));
        btnPlayAgain.setForeground(Color.WHITE);
        btnPlayAgain.setFont(new Font("Arial", Font.BOLD, 12));
        btnPlayAgain.setBounds(50, topMargin + 340, 150, 35);

        JButton btnLobby = new JButton("Volver al Lobby");
        btnLobby.setBackground(new Color(70, 70, 70));
        btnLobby.setForeground(Color.WHITE);
        btnLobby.setFont(new Font("Arial", Font.BOLD, 12));
        btnLobby.setBounds(390, topMargin + 340, 150, 35);

        JButton btnRepeatBet = new JButton("Repetir apuesta");
        btnRepeatBet.setBackground(new Color(255, 165, 0));
        btnRepeatBet.setForeground(Color.WHITE);
        btnRepeatBet.setFont(new Font("Arial", Font.BOLD, 12));
        btnRepeatBet.setBounds(220, topMargin + 340, 150, 35);

        panel.setBackground(new Color(34, 139, 34));
        panel.add(lblTitle);
        panel.add(lblSpinning);
        panel.add(resNumber);
        panel.add(resColor);
        panel.add(resBet);
        panel.add(resGain);
        panel.add(resSaldo);
        panel.add(textoExtra);
        panel.add(btnPlayAgain);
        panel.add(btnRepeatBet);
        panel.add(btnLobby);

        final int animationSteps = 45;
        final int[] tick = {0};
        animationTimer = new Timer(40, null);
        animationTimer.addActionListener(e -> {
            if (tick[0] < animationSteps) {
                int candidateNum = (int) (Math.random() * 37);
                String candidateColor = candidateNum == 0 ? "Cero" : (candidateNum % 2 == 0 ? "Negro" : "Rojo");
                lblSpinning.setText("Girando... " + candidateNum + " - " + candidateColor);
                resGain.setText("Ganancia: calculando premio...");
                resSaldo.setText("Saldo: actualizando saldo...");
                tick[0]++;
            } else {
                animationTimer.stop();
                AudioManager.stopRollDiceLoop();

                lblSpinning.setText("Resultado:");
                resNumber.setText("Número: " + number);
                resColor.setText("Color: " + colorName);
                int gain = won ? multiplier * bet : 0;
                resGain.setText("Ganancia: $" + gain);
                resSaldo.setText("Saldo: $" + finalMoney);
                AudioManager.playOutcomeSfx("roulette", pendingOutcomeDelta);
                textoExtra.setText(won ? "¡🎉 GANASTE! 🎉" : "Perdiste esta ronda.");
                textoExtra.setForeground(won ? Color.GREEN : Color.RED);
                btnPlayAgain.setEnabled(true);
                btnRepeatBet.setEnabled(true);
            }
        });
        animationTimer.start();

        btnPlayAgain.setEnabled(false);
        btnRepeatBet.setEnabled(false);

        btnRepeatBet.addActionListener(e -> repeatRouletteBet());
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));

        btnPlayAgain.addActionListener(e -> {
            if (animationTimer != null) {
                animationTimer.stop();
            }
            AudioManager.stopRollDiceLoop();
            // reset to input panel
            panel.removeAll();
            panel.revalidate();
            panel.repaint();
            createPanel();
            cajaApuesta.setText("");
            cajaApuesta.requestFocus();
        });

        panel.revalidate();
        panel.repaint();
    }

    private String convertBetType(String displayType) {
        switch (displayType) {
            case "Número":
                return "number";
            case "Color":
                return "color";
            case "Docena":
                return "dozen";
            case "Par/Impar":
                return "parity";
            case "Mitad":
                return "half";
            default:
                return "number";
        }
    }

    private int convertSelection(String selection, String betType) {
        switch (betType) {
            case "Número":
                return Integer.parseInt(selection);
            case "Color":
                return selection.contains("Rojo") ? 1 : 2;
            case "Docena":
                if (selection.equals("1-12")) return 1;
                if (selection.equals("13-24")) return 2;
                return 3;
            case "Par/Impar":
                return selection.equals("Impar") ? 1 : 2;
            case "Mitad":
                return selection.equals("1-18") ? 1 : 2;
            default:
                return 1;
        }
    }

    private String parseString(String json, String key) {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"";
        Matcher m = Pattern.compile(pattern).matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private int parseInt(String json, String key) {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)";
        Matcher m = Pattern.compile(pattern).matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private boolean parseBoolean(String json, String key) {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)";
        Matcher m = Pattern.compile(pattern).matcher(json);
        return m.find() && m.group(1).equals("true");
    }

    private void repeatRouletteBet() {
        if (lastBetAmount <= 0) {
            JOptionPane.showMessageDialog(panel, "No hay apuesta previa para repetir.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentMoney = username != null ? User_Login.obtenerSaldo(username) : currentMoney;
        if (lastBetAmount > currentMoney) {
            JOptionPane.showMessageDialog(panel, "Saldo insuficiente para repetir la apuesta.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        createPanel();
        if (lastBetTypeDisplay != null) {
            comboBetType.setSelectedItem(lastBetTypeDisplay);
        }
        updateSelectionOptions();
        if (lastSelectionDisplay != null) {
            comboSelection.setSelectedItem(lastSelectionDisplay);
        }
        cajaApuesta.setText(String.valueOf(lastBetAmount));
        handlePlayRoulette();
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public void onShow() {
        AudioManager.playMusic("roulette");
        Game_View.showGamePowerupText(username, "roulette");
    }

    @Override
    public void onHide() {
        AudioManager.pauseMusic("roulette");
        AudioManager.stopRollDiceLoop();
        if (animationTimer != null) {
            animationTimer.stop();
        }
        panel.removeAll();
        panel.revalidate();
        panel.repaint();
        pendingOutcomeDelta = 0;
    }

    @Override
    public String getViewName() {
        return "Roulette";
    }
}
