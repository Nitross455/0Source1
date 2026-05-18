import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SlotGameView implements Game_View.View {
    private JPanel panel;
    private String username;
    private JTextField cajaApuesta;
    private int lastBetAmount;
    private javax.swing.Timer animationTimer;
    private int pendingOutcomeDelta;

    public SlotGameView(String username) {
        this.username = username;
        createPanel();
    }

    private void createPanel() {
        if (panel == null) {
            panel = new Game_View.BackgroundPanel("Imagenes/slots.png");
        } else {
            panel.removeAll();
        }
        panel.setLayout(null);

        int topMargin = Game_View.getTopPanelHeight();
        int saldo = username != null ? Math.max(0, User_Login.obtenerSaldo(username)) : 0;

        JLabel lblTitle = new JLabel("🎰 TRAGAMONEDAS 🎰");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 800, 35);
        panel.add(lblTitle);

        JLabel lbl1 = new JLabel("Saldo:");
        lbl1.setFont(new Font("Arial", Font.BOLD, 12));
        lbl1.setForeground(Color.WHITE);
        JLabel lblSaldo = new JLabel("$" + saldo);
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 12));
        lblSaldo.setForeground(Color.WHITE);

        JLabel lbl2 = new JLabel("Apuesta:");
        lbl2.setFont(new Font("Arial", Font.BOLD, 12));
        lbl2.setForeground(Color.WHITE);
        cajaApuesta = new JTextField();
        cajaApuesta.setFont(new Font("Arial", Font.PLAIN, 12));

        JButton btnJugar = new JButton("🎰 Girar");
        btnJugar.setFont(new Font("Arial", Font.BOLD, 13));
        btnJugar.setBackground(new Color(255, 165, 0)); // Orange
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
        panel.add(btnJugar);
        panel.add(btnLobby);

        lblTitle.setBounds(0, topMargin + 10, 800, 35);
        lbl1.setBounds(30, topMargin + 60, 80, 25);
        lblSaldo.setBounds(110, topMargin + 60, 150, 25);
        lbl2.setBounds(30, topMargin + 100, 80, 25);
        cajaApuesta.setBounds(110, topMargin + 100, 150, 25);
        btnJugar.setBounds(80, topMargin + 160, 150, 40);
        btnLobby.setBounds(80, topMargin + 210, 150, 35);

        btnJugar.addActionListener(e -> handlePlaySlot(saldo));
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));
        panel.revalidate();
        panel.repaint();
    }

    private void handlePlaySlot(int saldo) {
        try {
            int bet = Integer.parseInt(cajaApuesta.getText());
            if (bet <= 0 || bet > saldo) {
                JOptionPane.showMessageDialog(panel, "Apuesta inválida", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            PythonSlotsRunner runner = new PythonSlotsRunner();
            AudioManager.playRollDiceLoop();
            String output = runner.runSlotsScript(saldo, bet);
            lastBetAmount = bet;

            int moneyOut = parseInt(output, "Money");
            int multiplier = parseInt(output, "Multiplier");
            String[] row1 = parseRow(output, "Row_1");
            String[] row2 = parseRow(output, "Row_2");
            String[] row3 = parseRow(output, "Row_3");

            int newMoney = moneyOut;
            if (username != null) {
                String consumedKey = null;
                String keyX2 = "slot_x2_next_win";
                if (moneyOut > saldo && User_Login.getPowerupCount(username, keyX2) > 0) {
                    int gain = moneyOut - saldo;
                    newMoney += gain;
                    User_Login.consumePowerup(username, keyX2, 1);
                    consumedKey = keyX2;
                }
                String freeKey = "free_slot_" + bet;
                if (User_Login.getPowerupCount(username, freeKey) > 0) {
                    newMoney += bet;
                    User_Login.consumePowerup(username, freeKey, 1);
                    consumedKey = freeKey;
                }
                User_Login.actualizarSaldo(username, newMoney);
                Game_View.updatePowerupDropdown(username, consumedKey);
                Game_View.showGamePowerupText(username, "slot");
                pendingOutcomeDelta = newMoney - saldo;
            }

            showResults(saldo, bet, multiplier, newMoney, row1, row2, row3);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel, "Ingresa números válidos", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException | InterruptedException ex) {
            AudioManager.stopRollDiceLoop();
            JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showResults(int startingSaldo, int bet, int multiplier, int finalMoney, String[] row1, String[] row2, String[] row3) {
        panel.removeAll();

        int topMargin = Game_View.getTopPanelHeight();

        JLabel lblTitle = new JLabel("🎰 RESULTADO 🎰");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(0, topMargin + 10, 960, 45);

        JLabel lblApuesta = new JLabel("Apuesta: $" + bet);
        lblApuesta.setBounds(40, topMargin + 65, 360, 30);
        lblApuesta.setForeground(Color.WHITE);
        lblApuesta.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel lblSpinning = new JLabel("Girando... ");
        lblSpinning.setFont(new Font("Arial", Font.BOLD, 22));
        lblSpinning.setBounds(40, topMargin + 100, 860, 35);
        lblSpinning.setForeground(Color.WHITE);

        JLabel lblRow1 = new JLabel("Row 1: -  -  -");
        JLabel lblRow2 = new JLabel("Row 2: -  -  -");
        JLabel lblRow3 = new JLabel("Row 3: -  -  -");
        lblRow1.setBounds(40, topMargin + 145, 880, 40);
        lblRow2.setBounds(40, topMargin + 190, 880, 40);
        lblRow3.setBounds(40, topMargin + 235, 880, 40);
        lblRow1.setFont(new Font("Monospaced", Font.BOLD, 28));
        lblRow2.setFont(new Font("Monospaced", Font.BOLD, 28));
        lblRow3.setFont(new Font("Monospaced", Font.BOLD, 28));
        lblRow1.setForeground(Color.WHITE);
        lblRow2.setForeground(Color.WHITE);
        lblRow3.setForeground(Color.WHITE);

        JLabel lblGanancia = new JLabel("Ganancia: calculando...");
        lblGanancia.setBounds(40, topMargin + 290, 500, 30);
        lblGanancia.setFont(new Font("Arial", Font.BOLD, 18));
        lblGanancia.setForeground(Color.WHITE);

        JLabel lblSaldo = new JLabel("Saldo: actualizando...");
        lblSaldo.setBounds(40, topMargin + 325, 500, 30);
        lblSaldo.setFont(new Font("Arial", Font.BOLD, 18));
        lblSaldo.setForeground(Color.WHITE);

        JButton btnPlayAgain = new JButton("Jugar de Nuevo");
        JButton btnLobby = new JButton("Volver al Lobby");
        JButton btnRepeatBet = new JButton("Repetir apuesta");

        btnPlayAgain.setBounds(40, topMargin + 370, 170, 36);
        btnRepeatBet.setBounds(225, topMargin + 370, 170, 36);
        btnLobby.setBounds(410, topMargin + 370, 170, 36);

        panel.add(lblTitle);
        panel.add(lblApuesta);
        panel.add(lblSpinning);
        panel.add(lblRow1);
        panel.add(lblRow2);
        panel.add(lblRow3);
        panel.add(lblGanancia);
        panel.add(lblSaldo);
        panel.add(btnPlayAgain);
        panel.add(btnRepeatBet);
        panel.add(btnLobby);
        
        final int animationSteps = 40;
        final int[] tick = {0};
        String[] symbols = new String[]{"_", "+", "*", "^", "$"};
        animationTimer = new javax.swing.Timer(60, null);
        animationTimer.addActionListener(e -> {
            if (tick[0] < animationSteps) {
                // show random rows
                String r1 = "Row 1: " + randomRowDisplay(symbols);
                String r2 = "Row 2: " + randomRowDisplay(symbols);
                String r3 = "Row 3: " + randomRowDisplay(symbols);
                lblRow1.setText(r1);
                lblRow2.setText(r2);
                lblRow3.setText(r3);
                lblGanancia.setText("Ganancia: calculando...");
                lblSaldo.setText("Saldo: actualizando...");
                tick[0]++;
            } else {
                animationTimer.stop();
                lblSpinning.setText("Resultado:");
                lblRow1.setText("Row 1: " + String.join("  ", row1));
                lblRow2.setText("Row 2: " + String.join("  ", row2));
                lblRow3.setText("Row 3: " + String.join("  ", row3));
                boolean won = multiplier > 0;
                lblGanancia.setText("Ganancia: $" + (won ? bet * multiplier : 0));
                lblSaldo.setText("Saldo: $" + finalMoney);
                lblGanancia.setForeground(won ? Color.GREEN : Color.RED);
                btnPlayAgain.setEnabled(true);
                btnRepeatBet.setEnabled(true);
                if (won) {
                    AudioManager.playCoin();
                } else {
                    AudioManager.playOutcomeSfx("slot", pendingOutcomeDelta);
                }
                AudioManager.stopRollDiceLoop();
            }
        });

        btnPlayAgain.setEnabled(false);
        btnRepeatBet.setEnabled(false);
        animationTimer.start();

        btnRepeatBet.addActionListener(e -> repeatSlotBet());
        btnLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));
        btnPlayAgain.addActionListener(e -> {
            if (animationTimer != null) {
                animationTimer.stop();
            }
            AudioManager.stopRollDiceLoop();
            createPanel();
            cajaApuesta.setText("");
            cajaApuesta.requestFocus();
        });

        panel.revalidate();
        panel.repaint();
    }

    private String randomRowDisplay(String[] symbols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0) sb.append("  ");
            sb.append(symbols[(int)(Math.random() * symbols.length)]);
        }
        return sb.toString();
    }

    private void repeatSlotBet() {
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
        handlePlaySlot(currentSaldo);
    }

    private int parseInt(String json, String key) throws IllegalArgumentException {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) return Integer.parseInt(m.group(1));
        throw new IllegalArgumentException("Key not found: " + key);
    }

    private String[] parseRow(String json, String key) throws IllegalArgumentException {
        String pattern = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\\[(.*?)\\]";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) {
            String inside = m.group(1).trim();
            if (inside.isEmpty()) return new String[0];
            String[] parts = inside.split(",");
            for (int i = 0; i < parts.length; i++) {
                parts[i] = parts[i].trim();
                if (parts[i].startsWith("\"") && parts[i].endsWith("\"")) {
                    parts[i] = parts[i].substring(1, parts[i].length() - 1);
                }
            }
            return parts;
        }
        throw new IllegalArgumentException("Key not found: " + key);
    }

    @Override
    public JPanel getPanel() { return panel; }
    @Override
    public void onShow() {
        AudioManager.playMusic("slot");
        Game_View.showGamePowerupText(username, "slot");
        cajaApuesta.requestFocus();
    }
    @Override
    public void onHide() {
        AudioManager.pauseMusic("slot");
        AudioManager.stopRollDiceLoop();
        if (animationTimer != null) {
            animationTimer.stop();
        }
        pendingOutcomeDelta = 0;
    }
    @Override
    public String getViewName() { return "Slot"; }
}
