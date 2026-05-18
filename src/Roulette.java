import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Roulette extends JFrame {

    private static final int STARTING_MONEY = 1000;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> crearVentanaApuesta(STARTING_MONEY));
    }

    public static void crearVentanaApuesta(int money) {
        JFrame ventana = new JFrame("Ruleta");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setLayout(null);
        ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JLabel lblSaldo = new JLabel("Saldo: $" + money);
        JLabel lblInstruccion = new JLabel("Ingresa tu apuesta como número entero:");
        JTextField txtBet = new JTextField();
        JButton btnApostar = new JButton("Apostar");
        JButton btnSalir = new JButton("Salir");

        ventana.add(lblSaldo);
        ventana.add(lblInstruccion);
        ventana.add(txtBet);
        ventana.add(btnApostar);
        ventana.add(btnSalir);

        final int baseWidth = 420;
        final int baseHeight = 260;
        ventana.addComponentListener(new ComponentListener() {
            private boolean resizing = false;

            @Override
            public void componentResized(ComponentEvent e) {
                if (resizing) return;
                resizing = true;
                int w = ventana.getWidth();
                int h = ventana.getHeight();
                double sx = (double) w / baseWidth;
                double sy = (double) h / baseHeight;

                lblSaldo.setBounds((int) (30 * sx), (int) (20 * sy), (int) (360 * sx), (int) (25 * sy));
                lblInstruccion.setBounds((int) (30 * sx), (int) (55 * sy), (int) (360 * sx), (int) (25 * sy));
                txtBet.setBounds((int) (30 * sx), (int) (95 * sy), (int) (240 * sx), (int) (40 * sy));
                btnApostar.setBounds((int) (280 * sx), (int) (95 * sy), (int) (140 * sx), (int) (40 * sy));
                btnSalir.setBounds((int) (30 * sx), (int) (150 * sy), (int) (140 * sx), (int) (40 * sy));
                resizing = false;
            }

            @Override
            public void componentMoved(ComponentEvent e) {}
            @Override
            public void componentShown(ComponentEvent e) {}
            @Override
            public void componentHidden(ComponentEvent e) {}
        });

        btnApostar.addActionListener(e -> {
            String betText = txtBet.getText().trim();
            int bet;
            try {
                bet = Integer.parseInt(betText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(ventana, "La apuesta debe ser un número entero.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (bet <= 0 || bet > money) {
                JOptionPane.showMessageDialog(ventana, "Apuesta inválida. Debe ser un entero positivo y menor o igual al saldo.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ventana.dispose();
            crearVentanaTipo(money, bet);
        });

        btnSalir.addActionListener(e -> System.exit(0));

        ventana.setVisible(true);
    }

    private static void crearVentanaTipo(int money, int bet) {
        JFrame ventana = new JFrame("Ruleta - Tipo de Apuesta");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setLayout(null);
        ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JLabel lblSaldo = new JLabel("Saldo: $" + money);
        JLabel lblBet = new JLabel("Apuesta: $" + bet);
        JLabel lblInstruccion = new JLabel("Selecciona el tipo de apuesta");

        JButton btnNumber = new JButton("Número");
        JButton btnColor = new JButton("Color");
        JButton btnDozen = new JButton("Docena");
        JButton btnParity = new JButton("Paridad");
        JButton btnHalf = new JButton("Mitad");
        JButton btnRegresar = new JButton("Regresar");

        ventana.add(lblSaldo);
        ventana.add(lblBet);
        ventana.add(lblInstruccion);
        ventana.add(btnNumber);
        ventana.add(btnColor);
        ventana.add(btnDozen);
        ventana.add(btnParity);
        ventana.add(btnHalf);
        ventana.add(btnRegresar);

        final int baseWidth = 420;
        final int baseHeight = 300;
        ventana.addComponentListener(new ComponentListener() {
            private boolean resizing = false;

            @Override
            public void componentResized(ComponentEvent e) {
                if (resizing) return;
                resizing = true;
                int w = ventana.getWidth();
                int h = ventana.getHeight();
                double sx = (double) w / baseWidth;
                double sy = (double) h / baseHeight;

                lblSaldo.setBounds((int) (30 * sx), (int) (20 * sy), (int) (340 * sx), (int) (25 * sy));
                lblBet.setBounds((int) (30 * sx), (int) (50 * sy), (int) (340 * sx), (int) (25 * sy));
                lblInstruccion.setBounds((int) (30 * sx), (int) (80 * sy), (int) (340 * sx), (int) (25 * sy));
                btnNumber.setBounds((int) (30 * sx), (int) (120 * sy), (int) (160 * sx), (int) (40 * sy));
                btnColor.setBounds((int) (220 * sx), (int) (120 * sy), (int) (160 * sx), (int) (40 * sy));
                btnDozen.setBounds((int) (30 * sx), (int) (175 * sy), (int) (160 * sx), (int) (40 * sy));
                btnParity.setBounds((int) (220 * sx), (int) (175 * sy), (int) (160 * sx), (int) (40 * sy));
                btnHalf.setBounds((int) (125 * sx), (int) (230 * sy), (int) (160 * sx), (int) (40 * sy));
                btnRegresar.setBounds((int) (125 * sx), (int) (285 * sy), (int) (160 * sx), (int) (40 * sy));
                resizing = false;
            }

            @Override
            public void componentMoved(ComponentEvent e) {}
            @Override
            public void componentShown(ComponentEvent e) {}
            @Override
            public void componentHidden(ComponentEvent e) {}
        });

        btnNumber.addActionListener(e -> {
            ventana.dispose();
            crearVentanaAccion(money, bet, "number");
        });
        btnColor.addActionListener(e -> {
            ventana.dispose();
            crearVentanaAccion(money, bet, "color");
        });
        btnDozen.addActionListener(e -> {
            ventana.dispose();
            crearVentanaAccion(money, bet, "dozen");
        });
        btnParity.addActionListener(e -> {
            ventana.dispose();
            crearVentanaAccion(money, bet, "parity");
        });
        btnHalf.addActionListener(e -> {
            ventana.dispose();
            crearVentanaAccion(money, bet, "half");
        });
        btnRegresar.addActionListener(e -> {
            ventana.dispose();
            crearVentanaApuesta(money);
        });

        ventana.setVisible(true);
    }

    private static void crearVentanaAccion(int money, int bet, String tipo) {
        JFrame ventana = new JFrame("Ruleta - Acción");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setLayout(null);
        ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JLabel lblSaldo = new JLabel("Saldo: $" + money);
        JLabel lblBet = new JLabel("Apuesta: $" + bet);
        JLabel lblTipo = new JLabel("Tipo: " + mapTipoLabel(tipo));
        JLabel lblInstruccion = new JLabel("Selecciona tu opción");

        JButton btnRegresar = new JButton("Regresar");
        ventana.add(lblSaldo);
        ventana.add(lblBet);
        ventana.add(lblTipo);
        ventana.add(lblInstruccion);
        ventana.add(btnRegresar);

        final int baseWidth = 900;
        final int baseHeight = 520;
        ventana.addComponentListener(new ComponentListener() {
            private boolean resizing = false;

            @Override
            public void componentResized(ComponentEvent e) {
                if (resizing) return;
                resizing = true;
                int w = ventana.getWidth();
                int h = ventana.getHeight();
                double sx = (double) w / baseWidth;
                double sy = (double) h / baseHeight;

                lblSaldo.setBounds((int) (30 * sx), (int) (20 * sy), (int) (400 * sx), (int) (25 * sy));
                lblBet.setBounds((int) (30 * sx), (int) (50 * sy), (int) (400 * sx), (int) (25 * sy));
                lblTipo.setBounds((int) (30 * sx), (int) (80 * sy), (int) (400 * sx), (int) (25 * sy));
                lblInstruccion.setBounds((int) (30 * sx), (int) (110 * sy), (int) (400 * sx), (int) (25 * sy));
                btnRegresar.setBounds((int) (30 * sx), (int) (450 * sy), (int) (140 * sx), (int) (40 * sy));
                resizing = false;
            }

            @Override
            public void componentMoved(ComponentEvent e) {}
            @Override
            public void componentShown(ComponentEvent e) {}
            @Override
            public void componentHidden(ComponentEvent e) {}
        });

        if (tipo.equals("number")) {
            int buttonWidth = 100;
            int buttonHeight = 50;
            int columns = 6;
            for (int value = 0; value <= 36; value++) {
                JButton btnNumero = new JButton(String.valueOf(value));
                int index = value;
                btnNumero.addActionListener(e -> {
                    ventana.dispose();
                    crearVentanaResultados(money, bet, tipo, index);
                });
                ventana.add(btnNumero);
                int row = value / columns;
                int col = value % columns;
                int x = 30 + col * (buttonWidth + 10);
                int y = 160 + row * (buttonHeight + 10);
                btnNumero.setBounds(x, y, buttonWidth, buttonHeight);
            }
        } else if (tipo.equals("color")) {
            JButton btnRojo = new JButton("Rojo");
            JButton btnNegro = new JButton("Negro");
            ventana.add(btnRojo);
            ventana.add(btnNegro);
            btnRojo.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 1);
            });
            btnNegro.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 2);
            });
            btnRojo.setBounds(30, 160, 160, 50);
            btnNegro.setBounds(220, 160, 160, 50);
        } else if (tipo.equals("dozen")) {
            JButton btnPrimera = new JButton("1ª (1-12)");
            JButton btnSegunda = new JButton("2ª (13-24)");
            JButton btnTercera = new JButton("3ª (25-36)");
            ventana.add(btnPrimera);
            ventana.add(btnSegunda);
            ventana.add(btnTercera);
            btnPrimera.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 1);
            });
            btnSegunda.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 2);
            });
            btnTercera.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 3);
            });
            btnPrimera.setBounds(30, 160, 180, 50);
            btnSegunda.setBounds(230, 160, 180, 50);
            btnTercera.setBounds(430, 160, 180, 50);
        } else if (tipo.equals("parity")) {
            JButton btnImpar = new JButton("Impar");
            JButton btnPar = new JButton("Par");
            ventana.add(btnImpar);
            ventana.add(btnPar);
            btnImpar.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 1);
            });
            btnPar.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 2);
            });
            btnImpar.setBounds(30, 160, 180, 50);
            btnPar.setBounds(230, 160, 180, 50);
        } else if (tipo.equals("half")) {
            JButton btnPrimeraMitad = new JButton("1-18");
            JButton btnSegundaMitad = new JButton("19-36");
            ventana.add(btnPrimeraMitad);
            ventana.add(btnSegundaMitad);
            btnPrimeraMitad.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 1);
            });
            btnSegundaMitad.addActionListener(e -> {
                ventana.dispose();
                crearVentanaResultados(money, bet, tipo, 2);
            });
            btnPrimeraMitad.setBounds(30, 160, 180, 50);
            btnSegundaMitad.setBounds(230, 160, 180, 50);
        }

        btnRegresar.addActionListener(e -> {
            ventana.dispose();
            crearVentanaTipo(money, bet);
        });
        ventana.setVisible(true);
    }

    public static void crearVentanaResultados(int money, int bet, String tipo, int action) {
        JFrame ventana = new JFrame("Ruleta - Resultados");
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setLayout(null);
        ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);

        PythonRouletteRunner runner = new PythonRouletteRunner();
        try {
            String output = runner.runRouletteScript(money, bet, tipo, action);
            int moneyOut = parseInt(output, "Money");
            int rouletteNum = parseInt(output, "Roulette_Num");
            String rouletteChar = parseString(output, "Roulette_Char");
            int multiplier = parseInt(output, "Multiplier");
            boolean won = parseBoolean(output, "Win");

            int updatedMoney = moneyOut;
            String finalMessage = won ? "¡Ganaste! Multiplicador: " + multiplier : "Perdiste. Intenta de nuevo.";
            String finalResultText = "Ruleta: " + rouletteNum + " - " + rouletteChar;

            JLabel lblSaldo = new JLabel("Saldo: Esperando resultado...");
            JLabel lblBet = new JLabel("Apuesta: $" + bet + " - " + mapTipoLabel(tipo) + "");
            JLabel lblAction = new JLabel("Opción: " + formatActionLabel(tipo, action));
            JLabel lblResult = new JLabel("Girando la ruleta...");
            JLabel lblMessage = new JLabel("Espera mientras se define el resultado...");

            JButton btnNuevo = new JButton(updatedMoney > 0 ? "Jugar de Nuevo" : "Reiniciar Juego");
            JButton btnSalir = new JButton("Salir");
            btnNuevo.setEnabled(false);

            ventana.add(lblSaldo);
            ventana.add(lblBet);
            ventana.add(lblAction);
            ventana.add(lblResult);
            ventana.add(lblMessage);
            ventana.add(btnNuevo);
            ventana.add(btnSalir);

            final int baseWidth = 420;
            final int baseHeight = 280;
            ventana.addComponentListener(new ComponentListener() {
                private boolean resizing = false;

                @Override
                public void componentResized(ComponentEvent e) {
                    if (resizing) return;
                    resizing = true;
                    int w = ventana.getWidth();
                    int h = ventana.getHeight();
                    double sx = (double) w / baseWidth;
                    double sy = (double) h / baseHeight;

                    lblSaldo.setBounds((int) (30 * sx), (int) (20 * sy), (int) (360 * sx), (int) (25 * sy));
                    lblBet.setBounds((int) (30 * sx), (int) (55 * sy), (int) (360 * sx), (int) (25 * sy));
                    lblAction.setBounds((int) (30 * sx), (int) (90 * sy), (int) (360 * sx), (int) (25 * sy));
                    lblResult.setBounds((int) (30 * sx), (int) (125 * sy), (int) (360 * sx), (int) (25 * sy));
                    lblMessage.setBounds((int) (30 * sx), (int) (160 * sy), (int) (360 * sx), (int) (25 * sy));
                    btnNuevo.setBounds((int) (30 * sx), (int) (200 * sy), (int) (160 * sx), (int) (40 * sy));
                    btnSalir.setBounds((int) (220 * sx), (int) (200 * sy), (int) (160 * sx), (int) (40 * sy));
                    resizing = false;
                }

                @Override
                public void componentMoved(ComponentEvent e) {}
                @Override
                public void componentShown(ComponentEvent e) {}
                @Override
                public void componentHidden(ComponentEvent e) {}
            });

            final int animationSteps = 45;
            final int[] tick = {0};
            Timer spinner = new Timer(40, null);
            spinner.addActionListener(e -> {
                if (tick[0] < animationSteps) {
                    int candidateNum = (int) (Math.random() * 37);
                    String candidateColor = candidateNum == 0 ? "Cero" : (candidateNum % 2 == 0 ? "Negro" : "Rojo");
                    lblResult.setText("Girando... " + candidateNum + " - " + candidateColor);
                    tick[0]++;
                } else {
                    spinner.stop();
                    lblResult.setText(finalResultText);
                    lblMessage.setText(finalMessage);
                    lblSaldo.setText("Saldo: $" + updatedMoney);
                    btnNuevo.setEnabled(true);
                }
            });
            spinner.start();

            btnNuevo.addActionListener(e -> {
                ventana.dispose();
                if (updatedMoney > 0) {
                    crearVentanaApuesta(updatedMoney);
                } else {
                    crearVentanaApuesta(STARTING_MONEY);
                }
            });
            btnSalir.addActionListener(e -> System.exit(0));

            ventana.setVisible(true);
        } catch (IOException | InterruptedException ex) {
            JOptionPane.showMessageDialog(ventana, "Error al ejecutar el script de Python: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ventana.dispose();
        }
    }

    private static String mapTipoLabel(String tipo) {
        return switch (tipo) {
            case "number" -> "Número";
            case "color" -> "Color";
            case "dozen" -> "Docena";
            case "parity" -> "Paridad";
            case "half" -> "Mitad";
            default -> tipo;
        };
    }

    private static String formatActionLabel(String tipo, int action) {
        return switch (tipo) {
            case "number" -> "Número " + action;
            case "color" -> action == 1 ? "Rojo" : "Negro";
            case "dozen" -> action == 1 ? "1-12" : action == 2 ? "13-24" : "25-36";
            case "parity" -> action == 1 ? "Impar" : "Par";
            case "half" -> action == 1 ? "1-18" : "19-36";
            default -> String.valueOf(action);
        };
    }

    private static int parseInt(String input, String key) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        throw new IllegalArgumentException("No se encontró el valor de " + key + " en la salida.");
    }

    private static String parseString(String input, String key) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("No se encontró el valor de " + key + " en la salida.");
    }

    private static boolean parseBoolean(String input, String key) {
        Pattern pattern = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return Boolean.parseBoolean(matcher.group(1));
        }
        throw new IllegalArgumentException("No se encontró el valor de " + key + " en la salida.");
    }
}
