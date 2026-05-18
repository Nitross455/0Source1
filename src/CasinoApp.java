import javax.swing.SwingUtilities;


public class CasinoApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            Game_View.initializeWindow();
            
            Game_View.switchView(new LoginView());
        });
    }
}
