import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BlackjackGameView implements Game_View.View {
    private JPanel panel;
    private String username;
    private JTextField cajaApuesta;
    private JLabel lblSaldo;
    private JLabel lblPlayer;
    private JLabel lblDealer;
    private JLabel lblTotals;
    private JLabel lblMessage;
    private JButton botonHit;
    private JButton botonStay;
    private JButton botonDouble;
    private JButton botonNuevo;
    private JButton botonStart;
    
    private PythonBlackJackRunner runner;
    private String currentSessionId;
    private String currentStateJson;
    private int currentSaldo;
    private int lastMoneyBeforeAction;

    public BlackjackGameView(String username) {
        this.username = username;
        this.runner = new PythonBlackJackRunner();
        this.currentSaldo = username != null ? Math.max(0, User_Login.obtenerSaldo(username)) : 0;
        createPanel();
    }

    private void createPanel() {
        panel = new Game_View.BackgroundPanel("Imagenes/blackjack.png");
        panel.setLayout(null);

        int topMargin = Game_View.getTopPanelHeight();

        JLabel lbl1 = new JLabel("Saldo:");
        lblSaldo = new JLabel(String.valueOf(currentSaldo));
        JLabel lbl2 = new JLabel("Apuesta:");
        cajaApuesta = new JTextField("10");

        if (username != null) {
            String inv = User_Login.getInventoryString(username);
            if (inv != null && !inv.isBlank()) {
                int bestBet = 0;
                for (String item : inv.split(";")) {
                    String[] kv = item.split(":", 2);
                    if (kv.length != 2 || !kv[0].startsWith("free_blackjack_")) continue;
                    try {
                        int bet = Integer.parseInt(kv[0].substring("free_blackjack_".length()));
                        if (bet > bestBet) bestBet = bet;
                    } catch (NumberFormatException ignored) {}
                }
                if (bestBet > 0) {
                    cajaApuesta.setText(String.valueOf(bestBet));
                    cajaApuesta.setEditable(false);
                }
            }

        }

        lblPlayer = new JLabel("Jugador: -");
        lblDealer = new JLabel("Dealer: -");
        lblTotals = new JLabel("Totales: -");
        lblMessage = new JLabel("Mensaje: -");

        botonStart = new JButton("Iniciar Ronda");
        botonHit = new JButton("Hit");
        botonStay = new JButton("Stay");
        botonDouble = new JButton("Double");
        botonNuevo = new JButton("Nueva Ronda");
        JButton botonLobby = new JButton("Volver al Lobby");

        panel.add(lbl1);
        panel.add(lblSaldo);
        panel.add(lbl2);
        panel.add(cajaApuesta);
        panel.add(lblPlayer);
        panel.add(lblDealer);
        panel.add(lblTotals);
        panel.add(lblMessage);
        panel.add(botonStart);
        panel.add(botonHit);
        panel.add(botonStay);
        panel.add(botonDouble);
        panel.add(botonNuevo);
        panel.add(botonLobby);

        lbl1.setBounds(30, topMargin + 30, 80, 25);
        lblSaldo.setBounds(110, topMargin + 30, 150, 25);
        lbl2.setBounds(30, topMargin + 70, 80, 25);
        cajaApuesta.setBounds(110, topMargin + 70, 150, 25);
        botonStart.setBounds(300, topMargin + 30, 170, 30);
        
        lblPlayer.setBounds(30, topMargin + 130, 440, 25);
        lblDealer.setBounds(30, topMargin + 160, 440, 25);
        lblTotals.setBounds(30, topMargin + 190, 440, 25);
        lblMessage.setBounds(30, topMargin + 220, 440, 25);
        
        botonHit.setBounds(30, topMargin + 260, 100, 35);
        botonStay.setBounds(140, topMargin + 260, 100, 35);
        botonDouble.setBounds(250, topMargin + 260, 100, 35);
        botonNuevo.setBounds(360, topMargin + 260, 110, 35);
        
        botonLobby.setBounds(30, topMargin + 310, 440, 25);

        botonHit.setEnabled(false);
        botonStay.setEnabled(false);
        botonDouble.setEnabled(false);
        botonNuevo.setEnabled(false);

        botonStart.addActionListener(e -> handleStartRound());
        botonHit.addActionListener(e -> handleAction("hit"));
        botonStay.addActionListener(e -> handleAction("stay"));
        botonDouble.addActionListener(e -> handleAction("double"));
        botonNuevo.addActionListener(e -> handleNewRound());
        botonLobby.addActionListener(e -> Game_View.switchView(new LobbyView(username)));
    }

    private void handleStartRound() {
        try {
            int bet = Integer.parseInt(cajaApuesta.getText().trim());
            boolean usedFreePlay = false;
            String consumedKey = null;

            if (username != null) {
                String freeKey = "free_blackjack_" + bet;
                if (User_Login.getPowerupCount(username, freeKey) > 0) {
                    User_Login.consumePowerup(username, freeKey, 1);
                    usedFreePlay = true;
                    consumedKey = freeKey;
                }
                Game_View.showGamePowerupText(username, "blackjack");
            }

            if (!usedFreePlay && (currentSaldo <= 0 || bet <= 0)) {
                JOptionPane.showMessageDialog(panel, "Saldo o apuesta inválida", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!usedFreePlay && bet > currentSaldo) {
                JOptionPane.showMessageDialog(panel, "La apuesta no puede ser mayor que el saldo", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            lastMoneyBeforeAction = currentSaldo;
            int moneyForScript = usedFreePlay ? currentSaldo + bet : currentSaldo;
            
            String output = runner.runBlackjackStart(moneyForScript, bet);
            currentStateJson = output;
            currentSessionId = parseString(output, "session_id");
            updateDisplay(output);
            
            currentSaldo = parseInt(output, "money");
            lblSaldo.setText(String.valueOf(currentSaldo));
            
            botonStart.setEnabled(false);
            cajaApuesta.setEditable(false);
            botonNuevo.setEnabled(true);
            adjustActionButtons(output);
            applyBlackjackPowerup(lastMoneyBeforeAction, currentSaldo, output);
            AudioManager.playOutcomeSfx("blackjack", currentSaldo - lastMoneyBeforeAction);

            if (username != null) {
                User_Login.actualizarSaldo(username, currentSaldo);
            }

            Game_View.updatePowerupDropdown(username, consumedKey);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel, "Ingrese un valor válido para la apuesta", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException | InterruptedException ex) {
            JOptionPane.showMessageDialog(panel, "Error al ejecutar el juego", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAction(String action) {
        try {
            lastMoneyBeforeAction = currentSaldo;
            String output = runner.runBlackjackStep(currentSessionId, action);
            currentStateJson = output;
            updateDisplay(output);
            adjustActionButtons(output);
            
            int newMoney = parseInt(output, "money");
            currentSaldo = newMoney;
            lblSaldo.setText(String.valueOf(currentSaldo));
            applyBlackjackPowerup(lastMoneyBeforeAction, newMoney, output);
            AudioManager.playOutcomeSfx("blackjack", currentSaldo - lastMoneyBeforeAction);

            if (username != null) {
                User_Login.actualizarSaldo(username, currentSaldo);
            }
        } catch (IOException | InterruptedException ex) {
            JOptionPane.showMessageDialog(panel, "Error al ejecutar acción", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleNewRound() {
        botonStart.setEnabled(true);
        botonHit.setEnabled(false);
        botonStay.setEnabled(false);
        botonDouble.setEnabled(false);
        botonNuevo.setEnabled(false);
        cajaApuesta.setEditable(true);
        lblPlayer.setText("Jugador: -");
        lblDealer.setText("Dealer: -");
        lblTotals.setText("Totales: -");
        lblMessage.setText("Mensaje: -");
        
        if (username != null) {
            User_Login.actualizarSaldo(username, currentSaldo);
        }
        currentStateJson = null;
        currentSessionId = null;
    }

    private void updateDisplay(String stateJson) {
        String playerCards = parseArray(stateJson, "player_cards");
        String dealerCards = parseArray(stateJson, "dealer_cards");
        int playerTotal = parseInt(stateJson, "player_total");
        int dealerTotal = parseInt(stateJson, "dealer_total");
        String phase = parseString(stateJson, "phase");
        String message = parseString(stateJson, "message");
        String result = parseString(stateJson, "result");

        lblPlayer.setText("Jugador: " + playerCards + " | Total: " + playerTotal);
        
        if ("PLAYER_TURN".equals(phase)) {
            String dealerVisible = hideDealerSecondCard(dealerCards);
            lblDealer.setText("Dealer: " + dealerVisible + " | Total: ?");
        } else {
            lblDealer.setText("Dealer: " + dealerCards + " | Total: " + dealerTotal);
        }
        
        lblTotals.setText("Fase: " + phase + " | Resultado: " + (result != null ? result : "-"));
        lblMessage.setText(message != null ? message : "");
    }

    private void adjustActionButtons(String stateJson) {
        String phase = parseString(stateJson, "phase");
        boolean canDouble = parseBoolean(stateJson, "can_double");
        boolean roundEnd = "ROUND_END".equals(phase);
        
        botonHit.setEnabled(!roundEnd && "PLAYER_TURN".equals(phase));
        botonStay.setEnabled(!roundEnd && "PLAYER_TURN".equals(phase));
        botonDouble.setEnabled(!roundEnd && "PLAYER_TURN".equals(phase) && canDouble);
    }

    private void applyBlackjackPowerup(int beforeMoney, int afterMoney, String stateJson) {
        if (username == null || stateJson == null) return;
        String result = parseString(stateJson, "result");
        if (result == null || !"WIN".equalsIgnoreCase(result.trim())) return;
        
        int winAmount = afterMoney - beforeMoney;
        if (winAmount <= 0) return;
        
        String key = "bj_x2_next_win";
        int cnt = User_Login.getPowerupCount(username, key);
        if (cnt > 0) {
            int newSaldo = afterMoney + winAmount;
            User_Login.actualizarSaldo(username, newSaldo);
            User_Login.consumePowerup(username, key, 1);
            currentSaldo = newSaldo;
            lblSaldo.setText(String.valueOf(currentSaldo));
            lblMessage.setText(lblMessage.getText() + " | 2x Power-up: +$" + winAmount);
            Game_View.updatePowerupDropdown(username, key);
            Game_View.showGamePowerupText(username, "blackjack");
        }
    }

    private String hideDealerSecondCard(String dealerCards) {
        if (dealerCards == null) return "[?]";
        String[] cards = dealerCards.split(", ");
        if (cards.length <= 1) return dealerCards;
        StringBuilder sb = new StringBuilder();
        sb.append(cards[0]).append(", [?]");
        return sb.toString();
    }

    // Parsing utilities
    private String parseString(String json, String key) {
        if (json == null) return null;
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private int parseInt(String json, String key) {
        if (json == null) return 0;
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private String parseArray(String json, String key) {
        if (json == null) return "[]";
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\[[^\\]]*\\])");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "[]";
    }

    private boolean parseBoolean(String json, String key) {
        if (json == null) return false;
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(true|false)");
        Matcher m = p.matcher(json);
        return m.find() && "true".equals(m.group(1));
    }

    @Override
    public JPanel getPanel() { return panel; }

    @Override
    public void onShow() {
        AudioManager.playMusic("blackjack");
        Game_View.showGamePowerupText(username, "blackjack");
        cajaApuesta.requestFocus();
    }

    @Override
    public void onHide() {
        AudioManager.pauseMusic("blackjack");
    }

    @Override
    public String getViewName() { return "Blackjack"; }
}
