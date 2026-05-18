import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class User_Login {
    private static final String USUARIOS_FILE = "usuarios.csv";

    public static void mostrarInterfaz() {
        JFrame frame = new JFrame("Gestor de Usuarios");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setBounds(30, 30, 80, 25);
        JTextField txtUsuario = new JTextField();
        txtUsuario.setBounds(110, 30, 200, 25);

        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setBounds(30, 70, 80, 25);
        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setBounds(110, 70, 200, 25);

        JButton btnCrear = new JButton("Crear Usuario");
        btnCrear.setBounds(30, 120, 130, 35);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(170, 120, 130, 35);

        JButton btnEliminar = new JButton("Eliminar Usuario");
        btnEliminar.setBounds(30, 170, 130, 35);

        JButton btnVer = new JButton("Ver Usuarios");
        btnVer.setBounds(170, 170, 130, 35);

        JTextArea txtResultado = new JTextArea();
        txtResultado.setBounds(30, 220, 340, 80);
        txtResultado.setEditable(false);
        JScrollPane scroll = new JScrollPane(txtResultado);
        scroll.setBounds(30, 220, 340, 80);

        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String usuario = txtUsuario.getText();
                String password = new String(txtPassword.getPassword());
                
                if (usuario.isEmpty() || password.isEmpty()) {
                    txtResultado.setText("Error: Usuario y contraseña no pueden estar vacíos");
                    return;
                }
                
                if (usuarioExiste(usuario)) {
                    txtResultado.setText("Error: El usuario ya existe");
                } else {
                    crearUsuario(usuario, password);
                    txtResultado.setText("✓ Usuario creado exitosamente");
                    txtUsuario.setText("");
                    txtPassword.setText("");
                }
            }
        });

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String usuario = txtUsuario.getText();
                String password = new String(txtPassword.getPassword());
                
                if (loginUsuario(usuario, password)) {
                    txtResultado.setText("✓ Login exitoso para: " + usuario);
                    txtUsuario.setText("");
                    txtPassword.setText("");
                } else {
                    txtResultado.setText("✗ Usuario o contraseña incorrectos");
                }
            }
        });

        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String usuario = txtUsuario.getText();
                String password = new String(txtPassword.getPassword());
                
                if (usuario.isEmpty()) {
                    txtResultado.setText("Error: Ingrese el usuario a eliminar");
                    return;
                }
                
                if (password.isEmpty()) {
                    txtResultado.setText("Error: Ingrese la contraseña para confirmar");
                    return;
                }
                
                int resultado = eliminarUsuario(usuario, password);
                if (resultado == 1) {
                    txtResultado.setText("✓ Usuario eliminado: " + usuario);
                    txtUsuario.setText("");
                    txtPassword.setText("");
                } else if (resultado == -1) {
                    txtResultado.setText("✗ Contraseña incorrecta");
                } else {
                    txtResultado.setText("✗ Usuario no encontrado");
                }
            }
        });

        btnVer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StringBuilder sb = new StringBuilder("Usuarios registrados:\n");
                List<String[]> usuarios = leerUsuarios();
                if (usuarios.isEmpty()) {
                    sb.append("(Ninguno)");
                } else {
                    for (String[] user : usuarios) {
                        String saldo = (user.length >= 3) ? user[2] : "1000";
                        sb.append("- ").append(user[0]).append(" | Saldo: $").append(saldo).append("\n");
                    }
                }
                txtResultado.setText(sb.toString());
            }
        });

        frame.add(lblUsuario);
        frame.add(txtUsuario);
        frame.add(lblPassword);
        frame.add(txtPassword);
        frame.add(btnCrear);
        frame.add(btnLogin);
        frame.add(btnEliminar);
        frame.add(btnVer);
        frame.add(scroll);

        final int baseWidth = 400; final int baseHeight = 350;
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = frame.getWidth();
                int h = frame.getHeight();
                double sx = (double) w / baseWidth;
                double sy = (double) h / baseHeight;

                lblUsuario.setBounds((int)(30*sx), (int)(30*sy), (int)(80*sx), (int)(25*sy));
                txtUsuario.setBounds((int)(110*sx), (int)(30*sy), (int)(200*sx), (int)(25*sy));

                lblPassword.setBounds((int)(30*sx), (int)(70*sy), (int)(80*sx), (int)(25*sy));
                txtPassword.setBounds((int)(110*sx), (int)(70*sy), (int)(200*sx), (int)(25*sy));

                btnCrear.setBounds((int)(30*sx), (int)(120*sy), (int)(130*sx), (int)(35*sy));
                btnLogin.setBounds((int)(170*sx), (int)(120*sy), (int)(130*sx), (int)(35*sy));
                btnEliminar.setBounds((int)(30*sx), (int)(170*sy), (int)(130*sx), (int)(35*sy));
                btnVer.setBounds((int)(170*sx), (int)(170*sy), (int)(130*sx), (int)(35*sy));

                scroll.setBounds((int)(30*sx), (int)(220*sy), (int)(340*sx), (int)(80*sy));

                int baseFont = Math.max(12, Math.min(18, (int)(14 * Math.min(sx, sy))));
                lblUsuario.setFont(new Font("Arial", Font.PLAIN, baseFont));
                lblPassword.setFont(new Font("Arial", Font.PLAIN, baseFont));
                txtUsuario.setFont(new Font("Arial", Font.PLAIN, baseFont));
                txtPassword.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnCrear.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnLogin.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnEliminar.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnVer.setFont(new Font("Arial", Font.PLAIN, baseFont));
                txtResultado.setFont(new Font("Monospaced", Font.PLAIN, Math.max(12, baseFont-1)));
                
                frame.revalidate();
                frame.repaint();
            }
            @Override
            public void componentShown(ComponentEvent e) {
                componentResized(e);
            }
        });

        frame.setVisible(true);
    }

    public static void crear_Usuario(){

    }

    public static void login_Usuario(){

    }

    public static void eliminar_Usuario(){

    }

    public static void crearUsuario(String usuario, String password) {
        Path path = Paths.get(USUARIOS_FILE);
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            bw.write(usuario + "," + password + ",1000,\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean loginUsuario(String usuario, String password) {
        List<String[]> usuarios = leerUsuarios();
        for (String[] user : usuarios) {
            if (user[0].equals(usuario) && user[1].equals(password)) {
                return true;
            }
        }
        return false;
    }

    public static int eliminarUsuario(String usuario, String password) {
        List<String[]> usuarios = leerUsuarios();
        
        String[] usuarioEncontrado = null;
        for (String[] user : usuarios) {
            if (user[0].equals(usuario)) {
                usuarioEncontrado = user;
                break;
            }
        }
        
        if (usuarioEncontrado == null) {
            return 0;
        }
        
        if (!usuarioEncontrado[1].equals(password)) {
            return -1;
        }
        
        usuarios.removeIf(user -> user[0].equals(usuario));

        Path path = Paths.get(USUARIOS_FILE);
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (String[] user : usuarios) {
                String saldo = (user.length >= 3) ? user[2] : "1000";
                String inv = (user.length >= 4) ? user[3] : "";
                bw.write(user[0] + "," + user[1] + "," + saldo + "," + inv + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 1; 
    }

    public static boolean usuarioExiste(String usuario) {
        List<String[]> usuarios = leerUsuarios();
        for (String[] user : usuarios) {
            if (user[0].equals(usuario)) {
                return true;
            }
        }
        return false;
    }

    public static List<String[]> leerUsuarios() {
        List<String[]> usuarios = new ArrayList<>();
        Path path = Paths.get(USUARIOS_FILE);
        if (!Files.exists(path)) {
            return usuarios;
        }

        List<String> lineas = null;
        try {
            lineas = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (MalformedInputException mie) {
            try {
                lineas = Files.readAllLines(path, Charset.forName("Cp1252"));
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (lineas != null) {
            for (String linea : lineas) {
                String[] partes = linea.split(",", 4);
                if (partes.length >= 2) {
                    String[] user = new String[4];
                    user[0] = partes[0];
                    user[1] = partes[1];
                    user[2] = partes.length >= 3 ? partes[2] : "1000";
                    user[3] = partes.length >= 4 ? partes[3] : "";
                    usuarios.add(user);
                }
            }
        }
        return usuarios;
    }

    public static boolean actualizarSaldo(String usuario, int nuevoSaldo) {
        List<String[]> usuarios = leerUsuarios();
        boolean encontrado = false;

        for (String[] user : usuarios) {
            if (user[0].equals(usuario)) {
                user[2] = String.valueOf(nuevoSaldo);
                encontrado = true;
                break;
            }
        }

        if (encontrado) {
            Path path = Paths.get(USUARIOS_FILE);
            try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (String[] user : usuarios) {
                    String saldo = (user.length >= 3) ? user[2] : "1000";
                    String inv = (user.length >= 4) ? user[3] : "";
                    bw.write(user[0] + "," + user[1] + "," + saldo + "," + inv + "\n");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return encontrado;
    }

    public static int obtenerSaldo(String usuario) {
        List<String[]> usuarios = leerUsuarios();
        for (String[] user : usuarios) {
            if (user[0].equals(usuario)) {
                try {
                    return Integer.parseInt(user[2]);
                } catch (NumberFormatException e) {
                    return 1000;
                }
            }
        }
        return -1; 
    }

    private static String getInventoryRaw(String usuario) {
        List<String[]> usuarios = leerUsuarios();
        for (String[] user : usuarios) {
            if (user[0].equals(usuario)) {
                return (user.length >= 4) ? user[3] : "";
            }
        }
        return "";
    }

    public static String getInventoryString(String usuario) {
        String raw = getInventoryRaw(usuario);
        if (raw == null || raw.isEmpty()) return "";
        return raw.replace(";", "; ");
    }

    public static int getPowerupCount(String usuario, String key) {
        String raw = getInventoryRaw(usuario);
        if (raw == null || raw.isEmpty()) return 0;
        String[] items = raw.split(";");
        for (String it : items) {
            String[] kv = it.split(":", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                try { return Integer.parseInt(kv[1]); } catch (NumberFormatException e) { return 0; }
            }
        }
        return 0;
    }

    private static java.util.Map<String, Integer> parseInventoryMap(String usuario) {
        String raw = getInventoryRaw(usuario);
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        if (raw == null || raw.trim().isEmpty()) return map;
        String[] parts = raw.split(";");
        for (String p : parts) {
            if (p == null || p.trim().isEmpty()) continue;
            String[] kv = p.split(":");
            if (kv.length != 2) continue;
            try {
                map.put(kv[0], Integer.parseInt(kv[1]));
            } catch (NumberFormatException ex) {

            }
        }
        return map;
    }

    public static String[] getInventoryDisplay(String usuario) {
        java.util.Map<String, Integer> map = parseInventoryMap(usuario);
        if (map.isEmpty()) return new String[] { "(No power-ups)" };
        java.util.List<String> out = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, Integer> e : map.entrySet()) {
            String key = e.getKey();
            int cnt = e.getValue();
            String display;
            
            if (key.startsWith("free_")) {
                
                String[] parts = key.split("_");
                if (parts.length >= 3) {
                    String game = parts[1];
                    String bet = parts.length >= 4 ? parts[2] : parts[2];
                    display = String.format("Free %s play $%s x%d", capitalize(game), bet, cnt);
                } else {
                    display = String.format("Free: %s x%d", key, cnt);
                }
            } else if (key.contains("x2") && key.contains("next")) {

                String game = key.split("_")[0];
                display = String.format("%s x2 on next win x%d", capitalize(game.replace("bj", "blackjack")), cnt);
            } else {
                display = String.format("%s x%d", key, cnt);
            }
            out.add(display);
        }
        return out.toArray(new String[0]);
    }

    public static String[] getInventoryDisplayForGame(String usuario, String gamePrefix) {
        java.util.Map<String, Integer> map = parseInventoryMap(usuario);
        java.util.List<String> out = new java.util.ArrayList<>();

        java.util.Set<String> acceptedPrefixes = new java.util.HashSet<>();
        acceptedPrefixes.add(gamePrefix);
        if ("minesweeper".equalsIgnoreCase(gamePrefix)) acceptedPrefixes.add("mines");
        if ("blackjack".equalsIgnoreCase(gamePrefix)) acceptedPrefixes.add("bj");
        if ("roulette".equalsIgnoreCase(gamePrefix)) acceptedPrefixes.add("roulette");
        for (java.util.Map.Entry<String, Integer> e : map.entrySet()) {
            String key = e.getKey();
            int cnt = e.getValue();
            if (key == null) continue;
            boolean matched = false;
            for (String p : acceptedPrefixes) {
                if (p == null) continue;
                if (key.contains(p) || key.startsWith("free_" + p) || key.startsWith(p + "_")) { matched = true; break; }
            }
            if (!matched) continue;
            String display;
            if (key.startsWith("free_")) {
                String[] parts = key.split("_");
                if (parts.length >= 3) {
                    String game = parts[1];
                    String bet = parts.length >= 4 ? parts[2] : parts[2];
                    display = String.format("Free %s play $%s x%d", capitalize(game), bet, cnt);
                } else {
                    display = String.format("Free: %s x%d", key, cnt);
                }
            } else if (key.contains("x2") && key.contains("next")) {
                String game = key.split("_")[0];
                display = String.format("%s x2 on next win x%d", capitalize(game.replace("bj", "blackjack")), cnt);
            } else {
                display = String.format("%s x%d", key, cnt);
            }
            out.add(display);
        }
        if (out.isEmpty()) return new String[] { "(No power-ups for this game)" };
        return out.toArray(new String[0]);
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    public static void addPowerup(String usuario, String key, int amount) {
        List<String[]> usuarios = leerUsuarios();
        boolean changed = false;
        for (String[] user : usuarios) {
            if (user[0].equals(usuario)) {
                String inv = (user.length >= 4) ? user[3] : "";
                // build map
                java.util.Map<String, Integer> map = new java.util.HashMap<>();
                if (inv != null && !inv.isEmpty()) {
                    for (String it : inv.split(";")) {
                        if (it.isBlank()) continue;
                        String[] kv = it.split(":", 2);
                        if (kv.length == 2) {
                            try { map.put(kv[0], Integer.parseInt(kv[1])); } catch (NumberFormatException ex) {}
                        }
                    }
                }
                map.put(key, map.getOrDefault(key, 0) + amount);
                StringBuilder sb = new StringBuilder();
                for (var e : map.entrySet()) {
                    if (sb.length() > 0) sb.append(";");
                    sb.append(e.getKey()).append(":").append(e.getValue());
                }
                user[3] = sb.toString();
                changed = true;
                break;
            }
        }
        if (changed) {

            Path path = Paths.get(USUARIOS_FILE);
            try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (String[] user : usuarios) {
                    String saldo = (user.length >= 3) ? user[2] : "1000";
                    String inv = (user.length >= 4) ? user[3] : "";
                    bw.write(user[0] + "," + user[1] + "," + saldo + "," + inv + "\n");
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    public static boolean consumePowerup(String usuario, String key, int amount) {
        List<String[]> usuarios = leerUsuarios();
        boolean changed = false;
        boolean consumed = false;
        for (String[] user : usuarios) {
            if (user[0].equals(usuario)) {
                String inv = (user.length >= 4) ? user[3] : "";
                java.util.Map<String, Integer> map = new java.util.HashMap<>();
                if (inv != null && !inv.isEmpty()) {
                    for (String it : inv.split(";")) {
                        if (it.isBlank()) continue;
                        String[] kv = it.split(":", 2);
                        if (kv.length == 2) {
                            try { map.put(kv[0], Integer.parseInt(kv[1])); } catch (NumberFormatException ex) {}
                        }
                    }
                }
                int cur = map.getOrDefault(key, 0);
                if (cur >= amount) {
                    cur -= amount;
                    if (cur > 0) map.put(key, cur); else map.remove(key);
                    StringBuilder sb = new StringBuilder();
                    for (var e : map.entrySet()) {
                        if (sb.length() > 0) sb.append(";");
                        sb.append(e.getKey()).append(":").append(e.getValue());
                    }
                    user[3] = sb.toString();
                    changed = true;
                    consumed = true;
                }
                break;
            }
        }
        if (changed) {
            Path path = Paths.get(USUARIOS_FILE);
            try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (String[] user : usuarios) {
                    String saldo = (user.length >= 3) ? user[2] : "1000";
                    String inv = (user.length >= 4) ? user[3] : "";
                    bw.write(user[0] + "," + user[1] + "," + saldo + "," + inv + "\n");
                }
            } catch (IOException e) { e.printStackTrace(); }
        }
        return consumed;
    }

    /**
     * Shows a modal login dialog and blocks until the user successfully logs in or closes the dialog.
     * @return the username of the successfully logged in user, or null if the dialog was closed without login
     */
    public static String mostrarInterfazBlocking() {
        final AtomicReference<String> loggedUser = new AtomicReference<>(null);

        JDialog dialog = new JDialog((Frame) null, "Gestor de Usuarios", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(null);
        dialog.setModal(true);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        dialog.setSize(screen);
        dialog.setLocationRelativeTo(null);

        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setBounds(30, 30, 80, 25);
        JTextField txtUsuario = new JTextField();
        txtUsuario.setBounds(110, 30, 200, 25);

        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setBounds(30, 70, 80, 25);
        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setBounds(110, 70, 200, 25);

        JButton btnCrear = new JButton("Crear Usuario");
        btnCrear.setBounds(30, 120, 130, 35);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(170, 120, 130, 35);

        JButton btnEliminar = new JButton("Eliminar Usuario");
        btnEliminar.setBounds(30, 170, 130, 35);

        JButton btnVer = new JButton("Ver Usuarios");
        btnVer.setBounds(170, 170, 130, 35);

        JTextArea txtResultado = new JTextArea();
        txtResultado.setBounds(30, 220, 340, 80);
        txtResultado.setEditable(false);
        JScrollPane scroll = new JScrollPane(txtResultado);
        scroll.setBounds(30, 220, 340, 80);

        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String usuario = txtUsuario.getText();
                String password = new String(txtPassword.getPassword());

                if (usuario.isEmpty() || password.isEmpty()) {
                    txtResultado.setText("Error: Usuario y contraseña no pueden estar vacíos");
                    return;
                }

                if (usuarioExiste(usuario)) {
                    txtResultado.setText("Error: El usuario ya existe");
                } else {
                    crearUsuario(usuario, password);
                    txtResultado.setText("✓ Usuario creado exitosamente");
                    txtUsuario.setText("");
                    txtPassword.setText("");
                }
            }
        });

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String usuario = txtUsuario.getText();
                String password = new String(txtPassword.getPassword());

                if (loginUsuario(usuario, password)) {
                    txtResultado.setText("✓ Login exitoso para: " + usuario);
                    loggedUser.set(usuario);
                    dialog.dispose();
                } else {
                    txtResultado.setText("✗ Usuario o contraseña incorrectos");
                }
            }
        });

        txtUsuario.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    txtPassword.requestFocus();
                }
            }
        });

        txtPassword.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    btnLogin.doClick();
                }
            }
        });

        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String usuario = txtUsuario.getText();

                if (usuario.isEmpty()) {
                    txtResultado.setText("Error: Ingrese el usuario a eliminar");
                    return;
                }

                int resultado = eliminarUsuario(usuario, new String(txtPassword.getPassword()));
                if (resultado == 1) {
                    txtResultado.setText("✓ Usuario eliminado: " + usuario);
                    txtUsuario.setText("");
                    txtPassword.setText("");
                } else if (resultado == -1) {
                    txtResultado.setText("✗ Contraseña incorrecta");
                } else {
                    txtResultado.setText("✗ Usuario no encontrado");
                }
            }
        });

        btnVer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StringBuilder sb = new StringBuilder("Usuarios registrados:\n");
                List<String[]> usuarios = leerUsuarios();
                if (usuarios.isEmpty()) {
                    sb.append("(Ninguno)");
                } else {
                    for (String[] user : usuarios) {
                        String saldo = (user.length >= 3) ? user[2] : "1000";
                        sb.append("- ").append(user[0]).append(" | Saldo: $").append(saldo).append("\n");
                    }
                }
                txtResultado.setText(sb.toString());
            }
        });

        dialog.add(lblUsuario);
        dialog.add(txtUsuario);
        dialog.add(lblPassword);
        dialog.add(txtPassword);
        dialog.add(btnCrear);
        dialog.add(btnLogin);
        dialog.add(btnEliminar);
        dialog.add(btnVer);
        dialog.add(scroll);

        final int baseWidth = 400; final int baseHeight = 350;
        dialog.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = dialog.getWidth();
                int h = dialog.getHeight();
                double sx = (double) w / baseWidth;
                double sy = (double) h / baseHeight;

                lblUsuario.setBounds((int)(30*sx), (int)(30*sy), (int)(80*sx), (int)(25*sy));
                txtUsuario.setBounds((int)(110*sx), (int)(30*sy), (int)(200*sx), (int)(25*sy));

                lblPassword.setBounds((int)(30*sx), (int)(70*sy), (int)(80*sx), (int)(25*sy));
                txtPassword.setBounds((int)(110*sx), (int)(70*sy), (int)(200*sx), (int)(25*sy));

                btnCrear.setBounds((int)(30*sx), (int)(120*sy), (int)(130*sx), (int)(35*sy));
                btnLogin.setBounds((int)(170*sx), (int)(120*sy), (int)(130*sx), (int)(35*sy));
                btnEliminar.setBounds((int)(30*sx), (int)(170*sy), (int)(130*sx), (int)(35*sy));
                btnVer.setBounds((int)(170*sx), (int)(170*sy), (int)(130*sx), (int)(35*sy));

                scroll.setBounds((int)(30*sx), (int)(220*sy), (int)(340*sx), (int)(80*sy));

                int baseFont = Math.max(12, Math.min(18, (int)(14 * Math.min(sx, sy))));
                lblUsuario.setFont(new Font("Arial", Font.PLAIN, baseFont));
                lblPassword.setFont(new Font("Arial", Font.PLAIN, baseFont));
                txtUsuario.setFont(new Font("Arial", Font.PLAIN, baseFont));
                txtPassword.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnCrear.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnLogin.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnEliminar.setFont(new Font("Arial", Font.PLAIN, baseFont));
                btnVer.setFont(new Font("Arial", Font.PLAIN, baseFont));
                txtResultado.setFont(new Font("Monospaced", Font.PLAIN, Math.max(12, baseFont-1)));
                
                dialog.revalidate();
                dialog.repaint();
            }
            @Override
            public void componentShown(ComponentEvent e) {
                componentResized(e);
            }
        });

        dialog.setVisible(true); 

        return loggedUser.get();
    }
}