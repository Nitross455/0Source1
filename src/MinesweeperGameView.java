import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;


public class MinesweeperGameView implements Game_View.View {
    private JPanel panel;
    private String username;
    private PythonMinesweeperRunner runner;
    private boolean gameActive;
    private boolean usedFreePlay = false;
    private int currentApuesta = 0;
    private int roundStartingBalance = 0;
    
    private JPanel inputPanel;
    private JPanel gamePanel;
    private JTextField cajaMinas;
    private JTextField cajaApuesta;
    private JLabel lblSaldo;
    private JLabel lblInfo;
    private JButton btnCashOut;
    private JButton[][] boardButtons;
    
    private static final int BOARD_SIZE = 5;

    public MinesweeperGameView(String username) {
        this.username = username;
        this.gameActive = false;
        try {
            this.runner = new PythonMinesweeperRunner();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error al inicializar Minesweeper: " + e.getMessage());
        }
        createPanel();
    }

    private void createPanel() {
        panel = new Game_View.BackgroundPanel("Imagenes/mine.png");
        panel.setLayout(null);

        int topMargin = Game_View.getTopPanelHeight();

        inputPanel = new JPanel();
        inputPanel.setLayout(null);
        inputPanel.setOpaque(false);
        inputPanel.setBounds(0, topMargin, 1000, 150);

        JLabel lbl1 = new JLabel("Saldo:");
        lblSaldo = new JLabel("$" + (username != null ? User_Login.obtenerSaldo(username) : 0));
        
        JLabel lbl2 = new JLabel("Minas (Max 24):");
        cajaMinas = new JTextField("3");
        
        JLabel lbl3 = new JLabel("Apuesta ($):");
        cajaApuesta = new JTextField("100");
        
        JButton btnStart = new JButton("Iniciar Partida");
        JButton btnLobby = new JButton("Volver al Lobby");

        inputPanel.add(lbl1);
        inputPanel.add(lblSaldo);
        inputPanel.add(lbl2);
        inputPanel.add(cajaMinas);
        inputPanel.add(lbl3);
        inputPanel.add(cajaApuesta);
        inputPanel.add(btnStart);
        inputPanel.add(btnLobby);

        lbl1.setBounds(30, 20, 80, 25);
        lblSaldo.setBounds(110, 20, 150, 25);
        lbl2.setBounds(30, 50, 120, 25);
        cajaMinas.setBounds(160, 50, 80, 25);
        lbl3.setBounds(30, 80, 120, 25);
        cajaApuesta.setBounds(160, 80, 80, 25);
        btnStart.setBounds(300, 50, 120, 35);
        btnLobby.setBounds(430, 50, 150, 35);

        btnStart.addActionListener(e -> handleStartGame());
        btnLobby.addActionListener(e -> {
            if (gameActive) {
                JOptionPane.showMessageDialog(panel, "Debes terminar el juego primero", "Advertencia", JOptionPane.WARNING_MESSAGE);
            } else {
                Game_View.switchView(new LobbyView(username));
            }
        });

        gamePanel = new JPanel();
        gamePanel.setLayout(null);
        gamePanel.setOpaque(false);
        gamePanel.setBounds(0, topMargin + 150, 1000, 500);

        lblInfo = new JLabel("Ingresa minas y apuesta para comenzar");
        lblInfo.setBounds(30, 20, 400, 25);
        gamePanel.add(lblInfo);

        btnCashOut = new JButton("Retirarse y Cobrar");
        btnCashOut.setBounds(30, 55, 150, 35);
        btnCashOut.setEnabled(false);
        btnCashOut.addActionListener(e -> handleCashOut());
        gamePanel.add(btnCashOut);

        boardButtons = new JButton[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                final int row = i;
                final int col = j;
                JButton btn = new JButton("?");
                btn.setFont(new Font("Arial", Font.BOLD, 14));
                btn.setOpaque(false);
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(true);
                btn.setEnabled(false);
                btn.addActionListener(e -> handleCellClick(row, col));
                boardButtons[i][j] = btn;
                gamePanel.add(btn);
                
                int cellSize = 45;
                int spacing = 5;
                btn.setBounds(30 + j * (cellSize + spacing), 100 + i * (cellSize + spacing), cellSize, cellSize);
            }
        }

        panel.add(inputPanel);
        panel.add(gamePanel);
    }

    private void handleStartGame() {
        try {
            int minas = Integer.parseInt(cajaMinas.getText().trim());
            int apuesta = Integer.parseInt(cajaApuesta.getText().trim());
            
            if (minas < 1 || minas >= 25) {
                JOptionPane.showMessageDialog(panel, "Minas debe estar entre 1 y 24", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (apuesta <= 0) {
                JOptionPane.showMessageDialog(panel, "Apuesta debe ser mayor a 0", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (username != null && apuesta > User_Login.obtenerSaldo(username)) {
                JOptionPane.showMessageDialog(panel, "Saldo insuficiente para esa apuesta", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            usedFreePlay = false;
            currentApuesta = apuesta;
            roundStartingBalance = username != null ? User_Login.obtenerSaldo(username) : 0;
            if (username != null) {
                String freeKey = "free_mines_" + apuesta;
                if (User_Login.getPowerupCount(username, freeKey) > 0) {
                    User_Login.consumePowerup(username, freeKey, 1);
                    usedFreePlay = true;
                    Game_View.showGamePowerupText(username, "minesweeper");
                } else {
                    // No free play, deduct the bet from saldo
                    int currentSaldo = User_Login.obtenerSaldo(username);
                    User_Login.actualizarSaldo(username, currentSaldo - apuesta);
                }
            }
            
            gameActive = true;
            cajaMinas.setEditable(false);
            cajaApuesta.setEditable(false);
            btnCashOut.setEnabled(true);
            
            List<String> res = runner.enviarComando("INIT " + BOARD_SIZE + " " + BOARD_SIZE + " " + minas + " " + apuesta);
            actualizarInterfaz(res);
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel, "Ingrese valores válidos", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(panel, "Error al iniciar el juego", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCellClick(int row, int col) {
        if (!gameActive) return;
        
        try {
            List<String> res = runner.enviarComando("CLICK " + row + " " + col);
            actualizarInterfaz(res);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(panel, "Error al procesar clic", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCashOut() {
        if (!gameActive) return;
        
        try {
            List<String> res = runner.enviarComando("CASHOUT");
            actualizarInterfaz(res);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(panel, "Error al cobrar", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarInterfaz(List<String> res) {
        if (res.size() < 4) {
            JOptionPane.showMessageDialog(panel, "Respuesta inválida del servidor", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String estado = res.get(0);
        String mult = res.get(1);
        String targetMult = res.get(2);
        String premio = res.get(3);

        lblInfo.setText(String.format("Mult actual: x%s | Target: x%s | Acumulado: $%s", mult, targetMult, premio));

        for (int i = 0; i < BOARD_SIZE; i++) {
            if (i + 4 >= res.size()) break;
            String[] tokens = res.get(i + 4).split(" ");
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (j >= tokens.length) break;
                JButton btn = boardButtons[i][j];
                String val = tokens[j];

                if (val.equals("?")) {
                    btn.setText("?");
                    btn.setEnabled(true);
                    btn.setOpaque(false);
                    btn.setContentAreaFilled(false);
                } else {
                    btn.setText(val.equals("M") ? "💣" : "✓");
                    btn.setEnabled(false);
                    if (val.equals("M")) {
                        btn.setBackground(new Color(255, 100, 100));
                        btn.setOpaque(true);
                        btn.setContentAreaFilled(true);
                    }
                }
            }
        }

        if (!estado.equals("JUGANDO")) {
            gameActive = false;
            btnCashOut.setEnabled(false);
            
            if (username != null) {
                try {
                    int premioInt = (int) Double.parseDouble(premio);
                    int saldoActual = User_Login.obtenerSaldo(username);

                    if (estado.equals("DERROTA")) {
                    } else if (estado.equals("VICTORIA") || estado.equals("RETIRO")) {
                        
                        User_Login.actualizarSaldo(username, saldoActual + premioInt);

                        if (estado.equals("VICTORIA")) {
                            String keyX2 = "mines_x2_next_win";
                            if (User_Login.getPowerupCount(username, keyX2) <= 0) {
                                keyX2 = "minesweeper_x2_next_win";
                            }
                            if (User_Login.getPowerupCount(username, keyX2) > 0) {
                                User_Login.consumePowerup(username, keyX2, 1);
                                int saldoAfter = User_Login.obtenerSaldo(username);
                                User_Login.actualizarSaldo(username, saldoAfter + premioInt);
                                Game_View.showGamePowerupText(username, "minesweeper");
                            }
                        }
                    }

                    int finalSaldo = User_Login.obtenerSaldo(username);
                    AudioManager.playOutcomeSfx("minesweeper", finalSaldo - roundStartingBalance);
                } catch (NumberFormatException ex) {
                    
                }
            }
            
            if (estado.equals("VICTORIA")) {
                JOptionPane.showMessageDialog(panel, "¡Ganaste!\nPremio: $" + premio, "VICTORIA", JOptionPane.INFORMATION_MESSAGE);
            } else if (estado.equals("DERROTA")) {
                JOptionPane.showMessageDialog(panel, "¡Perdiste!\nBomba encontrada.", "DERROTA", JOptionPane.ERROR_MESSAGE);
            } else if (estado.equals("RETIRO")) {
                JOptionPane.showMessageDialog(panel, "Te retiraste a tiempo.\nPremio: $" + premio, "RETIRO", JOptionPane.INFORMATION_MESSAGE);
            }

            Game_View.showGamePowerupText(username, "minesweeper");

            resetGame();
        } else {
            try {
                double multVal = Double.parseDouble(mult);
                btnCashOut.setEnabled(multVal > 1.00);
            } catch (NumberFormatException e) {
                btnCashOut.setEnabled(false);
            }
        }
    }

    private void resetGame() {
        gameActive = false;
        cajaMinas.setEditable(true);
        cajaApuesta.setEditable(true);
        btnCashOut.setEnabled(false);
        
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                boardButtons[i][j].setText("?");
                boardButtons[i][j].setEnabled(false);
                boardButtons[i][j].setOpaque(false);
                boardButtons[i][j].setContentAreaFilled(false);
                boardButtons[i][j].setBackground(null);
            }
        }
        
        lblInfo.setText("Ingresa minas y apuesta para comenzar");
        lblSaldo.setText("$" + (username != null ? User_Login.obtenerSaldo(username) : 0));
    }

    @Override
    public JPanel getPanel() { return panel; }

    @Override
    public void onShow() {
        AudioManager.playMusic("minesweeper");
        if (username != null) {
            lblSaldo.setText("$" + User_Login.obtenerSaldo(username));
        }
        Game_View.showGamePowerupText(username, "minesweeper");
    }

    @Override
    public void onHide() {
        AudioManager.pauseMusic("minesweeper");
        if (gameActive && runner != null) {
            runner.cerrarProceso();
            gameActive = false;
        }
    }

    @Override
    public String getViewName() { return "Minesweeper"; }
}
