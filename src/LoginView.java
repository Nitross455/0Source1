import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginView implements Game_View.View {
    private JPanel panel;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JTextArea txtResultado;
    private JScrollPane scroll;

    public LoginView() {
        createPanel();
    }

    private void createPanel() {
        panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(240, 248, 255)); 

        JLabel lblTitle = new JLabel("🎰 CASINO GAMES 🎰");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(25, 25, 112));
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        lblTitle.setBounds(50, 10, 300, 35);
        panel.add(lblTitle);

        JLabel lblUsuario = new JLabel("👤 Usuario:");
        lblUsuario.setFont(new Font("Arial", Font.BOLD, 12));
        lblUsuario.setForeground(new Color(25, 25, 112));
        lblUsuario.setBounds(30, 70, 80, 25);
        panel.add(lblUsuario);

        JLabel lblPassword = new JLabel("🔒 Contraseña:");
        lblPassword.setFont(new Font("Arial", Font.BOLD, 12));
        lblPassword.setForeground(new Color(25, 25, 112));
        lblPassword.setBounds(30, 110, 120, 25);
        panel.add(lblPassword);

        txtUsuario = new JTextField();
        txtUsuario.setBounds(160, 70, 200, 25);
        txtUsuario.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(txtUsuario);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(160, 110, 200, 25);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(txtPassword);

        JButton btnCrear = createAuthButton("Crear Usuario");
        btnCrear.setBounds(30, 160, 130, 35);
        panel.add(btnCrear);

        JButton btnLogin = createAuthButton("Login");
        btnLogin.setBackground(new Color(34, 139, 34)); // Green
        btnLogin.setBounds(170, 160, 130, 35);
        panel.add(btnLogin);

        JButton btnEliminar = createAuthButton("Eliminar Usuario");
        btnEliminar.setBounds(30, 210, 130, 35);
        panel.add(btnEliminar);

        JButton btnVer = createAuthButton("Ver Usuarios");
        btnVer.setBounds(170, 210, 130, 35);
        panel.add(btnVer);

        txtResultado = new JTextArea();
        txtResultado.setBounds(30, 260, 340, 80);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font("Arial", Font.PLAIN, 11));
        txtResultado.setBackground(new Color(255, 255, 255));
        scroll = new JScrollPane(txtResultado);
        scroll.setBounds(30, 260, 340, 80);
        panel.add(scroll);

        btnCrear.addActionListener(e -> handleCrearUsuario());
        btnLogin.addActionListener(e -> handleLogin());
        btnEliminar.addActionListener(e -> handleEliminarUsuario());
        btnVer.addActionListener(e -> handleVerUsuarios());

        txtUsuario.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    txtPassword.requestFocus();
                }
            }
        });

        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        });
    }

    private JButton createAuthButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(new Color(70, 130, 180)); // Steel blue
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        return btn;
    }

    private void handleCrearUsuario() {
        String usuario = txtUsuario.getText();
        String password = new String(txtPassword.getPassword());

        if (usuario.isEmpty() || password.isEmpty()) {
            txtResultado.setText("Error: Usuario y contraseña no pueden estar vacíos");
            return;
        }

        if (User_Login.usuarioExiste(usuario)) {
            txtResultado.setText("Error: El usuario ya existe");
        } else {
            User_Login.crearUsuario(usuario, password);
            txtResultado.setText("✓ Usuario creado exitosamente");
            txtUsuario.setText("");
            txtPassword.setText("");
        }
    }

    private void handleLogin() {
        String usuario = txtUsuario.getText();
        String password = new String(txtPassword.getPassword());

        if (User_Login.loginUsuario(usuario, password)) {
            txtResultado.setText("✓ Login exitoso para: " + usuario);

            Game_View.switchView(new LobbyView(usuario));
        } else {
            txtResultado.setText("✗ Usuario o contraseña incorrectos");
        }
    }

    private void handleEliminarUsuario() {
        String usuario = txtUsuario.getText();

        if (usuario.isEmpty()) {
            txtResultado.setText("Error: Ingresa el usuario a eliminar");
            return;
        }

        if (!User_Login.usuarioExiste(usuario)) {
            txtResultado.setText("Error: El usuario no existe");
        } else {
            int resultado = User_Login.eliminarUsuario(usuario, new String(txtPassword.getPassword()));
            if (resultado == 1) {
                txtResultado.setText("✓ Usuario eliminado exitosamente");
                txtUsuario.setText("");
                txtPassword.setText("");
            } else if (resultado == -1) {
                txtResultado.setText("✗ Contraseña incorrecta");
            } else {
                txtResultado.setText("✗ Error al eliminar usuario");
            }
        }
    }

    private void handleVerUsuarios() {
        java.util.List<String[]> usuarios = User_Login.leerUsuarios();
        StringBuilder sb = new StringBuilder();
        for (String[] user : usuarios) {
            sb.append("Usuario: ").append(user[0]).append("\n");
        }
        txtResultado.setText(sb.toString());
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @Override
    public void onShow() {

        Game_View.hideTopPowerupDropdown();
        AudioManager.pauseCurrentMusic();
        txtUsuario.requestFocus();
    }

    @Override
    public void onHide() {

        txtUsuario.setText("");
        txtPassword.setText("");
    }

    @Override
    public String getViewName() {
        return "Login";
    }
}
