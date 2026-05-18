import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.*;

public class Gacha {
    private final String username;
    private final Random rnd = new Random();

    public Gacha(String username) {
        this.username = username;
    }

    public void crearVentana() {
        
        JDialog dialog = new JDialog((java.awt.Frame) null, "Gacha - Tienda de Power-ups", true);
        dialog.setSize(420, 360);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(null);
        AudioManager.playMusic("gacha");
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                AudioManager.playMusic("lobby");
            }

            @Override
            public void windowClosing(WindowEvent e) {
                AudioManager.playMusic("lobby");
            }
        });

        final int normalCost = 50;
        final int premiumCost = 500;

        JLabel lblSaldo = new JLabel("Saldo: $" + User_Login.obtenerSaldo(username));
        lblSaldo.setBounds(20, 10, 360, 25);
        dialog.add(lblSaldo);

        JLabel lblPossible = new JLabel("Posibles premios:");
        lblPossible.setBounds(20, 70, 120, 25);
        String[] possiblePrizes = new String[] {
            "Small cash refund (low)",
            "Free game $10 (all mini games)",
            "Free game $30 (all mini games)",
            "EPIC: Free game $50 (all mini games)",
            "SUPER RARE: Free game $500 (all mini games)",
            "Small x2 power-up (Dice/Penny/Slot)",
            "Blackjack/Roulette/Mines/Chicken x2 next win"
        };
        javax.swing.JComboBox<String> cmbPrizes = new javax.swing.JComboBox<>(possiblePrizes);
        cmbPrizes.setBounds(140, 70, 250, 25);
        cmbPrizes.setToolTipText("Lista de premios posibles (probabilidades varían)");
        dialog.add(lblPossible);
        dialog.add(cmbPrizes);

        JLabel lblRare = new JLabel("Mejores (raros):");
        lblRare.setBounds(20, 100, 120, 25);
        String[] rarePrizes = new String[] {
            "SUPER RARE: Single Free Dice $500",
            "SUPER RARE: Single Free Penny $500",
            "SUPER RARE: Single Free Slot $500",
            "SUPER RARE: Single Free Chicken $500",
            "SUPER RARE: Single Free Blackjack $500",
            "SUPER RARE: Single Free Roulette $500",
            "SUPER RARE: Single Free Mines $500"
        };
        javax.swing.JComboBox<String> cmbRare = new javax.swing.JComboBox<>(rarePrizes);
        cmbRare.setBounds(140, 100, 250, 25);
        cmbRare.setToolTipText("Top 5 premios raros (muy baja probabilidad)");
        dialog.add(lblRare);
        dialog.add(cmbRare);

        JButton btnRoll = new JButton("Roll (cost X)");
        btnRoll.setText("Roll ($" + normalCost + ")");
        btnRoll.setBounds(20, 130, 180, 35);
        JButton btnPremium = new JButton("Premium Roll ($" + premiumCost + ")");
        btnPremium.setBounds(210, 130, 180, 35);

            dialog.add(btnRoll);
            dialog.add(btnPremium);

        btnRoll.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    doRoll(normalCost, false, lblSaldo);
                } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Ingrese un costo válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnPremium.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    doRoll(premiumCost, true, lblSaldo);
                } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Ingrese un costo válido.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton btnBack = new JButton("Volver al Lobby");
        btnBack.setBounds(120, 200, 160, 35);
        dialog.add(btnBack);
        btnBack.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void doRoll(int cost, boolean premium, JLabel lblSaldo) {
        int saldo = User_Login.obtenerSaldo(username);
        if (saldo < cost) {
            JOptionPane.showMessageDialog(null, "Saldo insuficiente.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int newSaldo = saldo - cost;
        User_Login.actualizarSaldo(username, newSaldo);
        lblSaldo.setText("Saldo: $" + newSaldo);

        double targetRtp = 0.90; 

        class Prize {
            String label;
            String key; 
            int count;
            double value; 
            double weight;
            Prize(String label, String key, int count, double value, double weight) {
                this.label = label; this.key = key; this.count = count; this.value = value; this.weight = weight;
            }
        }

        List<Prize> prizes = new ArrayList<>();
        
        prizes.add(new Prize("Small cash refund", null, 0, Math.max(1, cost * 0.12), 1500));

        prizes.add(new Prize("Free Dice play $10 x1", "free_dice_10", 1, 5.0, 700));
        prizes.add(new Prize("Free Penny play $10 x1", "free_penny_10", 1, 5.0, 680));
        prizes.add(new Prize("Free Slot play $10 x1", "free_slot_10", 1, 5.0, 680));
        prizes.add(new Prize("Free Roulette play $10 x1", "free_roulette_10", 1, 5.0, 680));
        prizes.add(new Prize("Free Chicken play $10 x1", "free_chicken_10", 1, 5.0, 680));
        prizes.add(new Prize("Free Blackjack play $10 x1", "free_blackjack_10", 1, 5.0, 650));
        prizes.add(new Prize("Free Mines play $10 x1", "free_mines_10", 1, 5.0, 680));

        prizes.add(new Prize("Free Dice play $30 x1", "free_dice_30", 1, 12.0, 260));
        prizes.add(new Prize("Free Penny play $30 x1", "free_penny_30", 1, 12.0, 250));
        prizes.add(new Prize("Free Slot play $30 x1", "free_slot_30", 1, 12.0, 250));
        prizes.add(new Prize("Free Roulette play $30 x1", "free_roulette_30", 1, 12.0, 250));
        prizes.add(new Prize("Free Chicken play $30 x1", "free_chicken_30", 1, 12.0, 250));
        prizes.add(new Prize("Free Blackjack play $30 x1", "free_blackjack_30", 1, 12.0, 230));
        prizes.add(new Prize("Free Mines play $30 x1", "free_mines_30", 1, 12.0, 250));

        prizes.add(new Prize("Roulette x2 next win", "roulette_x2_next_win", 1, 15.0, 180));
        prizes.add(new Prize("Dice x2 next win", "dice_x2_next_win", 1, 6.0, 500));
        prizes.add(new Prize("Penny x2 next win", "penny_x2_next_win", 1, 6.0, 450));
        prizes.add(new Prize("Slot x2 next win", "slot_x2_next_win", 1, 8.0, 350));
        prizes.add(new Prize("Blackjack x2 next win", "bj_x2_next_win", 1, 40.0, 120));
        prizes.add(new Prize("Mines x2 next win", "mines_x2_next_win", 1, 15.0, 180));
        prizes.add(new Prize("Chicken x2 next win", "chicken_x2_next_win", 1, 15.0, 180));

        prizes.add(new Prize("EPIC: Free Dice play $50 x1", "free_dice_50", 1, 25.0, 75));
        prizes.add(new Prize("EPIC: Free Penny play $50 x1", "free_penny_50", 1, 25.0, 70));
        prizes.add(new Prize("EPIC: Free Slot play $50 x1", "free_slot_50", 1, 25.0, 70));
        prizes.add(new Prize("EPIC: Free Roulette play $50 x1", "free_roulette_50", 1, 25.0, 70));
        prizes.add(new Prize("EPIC: Free Chicken play $50 x1", "free_chicken_50", 1, 25.0, 70));
        prizes.add(new Prize("EPIC: Free Blackjack play $50 x1", "free_blackjack_50", 1, 25.0, 65));
        prizes.add(new Prize("EPIC: Free Mines play $50 x1", "free_mines_50", 1, 25.0, 70));

        prizes.add(new Prize("SUPER RARE: Single Free Dice $500", "free_dice_500", 1, 300.0, 6));
        prizes.add(new Prize("SUPER RARE: Single Free Penny $500", "free_penny_500", 1, 300.0, 6));
        prizes.add(new Prize("SUPER RARE: Single Free Slot $500", "free_slot_500", 1, 300.0, 6));
        prizes.add(new Prize("SUPER RARE: Single Free Chicken $500", "free_chicken_500", 1, 300.0, 6));
        prizes.add(new Prize("SUPER RARE: Single Free Blackjack $500", "free_blackjack_500", 1, 300.0, 6));
        prizes.add(new Prize("SUPER RARE: Single Free Roulette $500", "free_roulette_500", 1, 300.0, 5));
        prizes.add(new Prize("SUPER RARE: Single Free Mines $500", "free_mines_500", 1, 300.0, 5));

        prizes.add(new Prize("JACKPOT cash bonus", null, 0, cost * 2.0, 5));

        double sum_w = 0.0;
        double sum_wv = 0.0;
        for (Prize p : prizes) { sum_w += p.weight; sum_wv += p.weight * p.value; }

        double E_target = targetRtp * cost;
        double w0 = 0.0;
        if (E_target > 0) {
            w0 = (sum_wv / E_target) - sum_w;
            if (w0 < 0) {

                double scale = 0.6;
                sum_w = 0.0; sum_wv = 0.0;
                for (Prize p : prizes) { p.weight *= scale; sum_w += p.weight; sum_wv += p.weight * p.value; }
                w0 = (sum_wv / E_target) - sum_w;
                if (w0 < 0) {
                    w0 = Math.max(1000.0, sum_w * 10.0);
                }
            }
        } else {
            w0 = 10000.0;
        }
        
        if (premium) {
            w0 *= 0.05; 
        } else {
            w0 *= 0.20; 
        }

        List<Double> cum = new ArrayList<>();
        List<Prize> pool = new ArrayList<>();
        double total = w0;
        cum.add(total); pool.add(null); 
        for (Prize p : prizes) { total += p.weight; cum.add(total); pool.add(p); }

        double r = rnd.nextDouble() * total;
        int chosenIdx = 0;
        for (int i = 0; i < cum.size(); i++) { if (r <= cum.get(i)) { chosenIdx = i; break; } }

        String prizeText = "No prize";
        if (chosenIdx == 0) {

            int refund = 0;
            if (premium) {
                int minRefund = Math.max(1, cost / 4);
                int maxRefund = cost;
                refund = minRefund + rnd.nextInt(maxRefund - minRefund + 1);
                prizeText = "Refund! - Ganaste $" + refund + "!";
            } else {

                int minRefund = Math.max(1, cost / 8);
                int maxRefund = Math.max(minRefund, cost / 4);
                refund = minRefund + rnd.nextInt(maxRefund - minRefund + 1);
                prizeText = "Refund! - Ganaste $" + refund + "!";
            }
            User_Login.actualizarSaldo(username, newSaldo + refund);
        } else {
            Prize sel = pool.get(chosenIdx);
            if (sel.key == null) {
                int add = (int)Math.round(sel.value);
                User_Login.actualizarSaldo(username, newSaldo + add);
                prizeText = sel.label + " - Ganaste $" + add + "!";
            } else {
                User_Login.addPowerup(username, sel.key, sel.count);
                prizeText = "Power-up: " + sel.label + " x" + sel.count;
            }
        }
        
        int finalSaldo = User_Login.obtenerSaldo(username);
        lblSaldo.setText("Saldo: $" + finalSaldo);
        JOptionPane.showMessageDialog(null, "Resultado: " + prizeText, "Gacha", JOptionPane.INFORMATION_MESSAGE);
    }
}
