/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.border.Border;
import javax.swing.JTextField;

/**
 *
 * @author dedef
 */
public class FormLogin extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormLogin.class.getName());

    /**
     * Creates new form FormLogin
     */
    public FormLogin(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        setLocationRelativeTo(null); // ini yang buat muncul di tengah

        // Field 3
        jTextField3.setOpaque(false);
        jTextField3.setBackground(new Color(0, 0, 0, 0));

        // Field 4
        jPasswordField1.setOpaque(false);
        jPasswordField1.setBackground(new Color(0, 0, 0, 0));

        // Username
        jTextField3.setText("Username");
        jTextField3.setForeground(Color.GRAY);
        jTextField3.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (jTextField3.getText().equals("Username")) {
                    jTextField3.setText("");
                    jTextField3.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (jTextField3.getText().isEmpty()) {
                    jTextField3.setText("Username");
                    jTextField3.setForeground(Color.GRAY);
                }
            }
        });

// Password placeholder awal
        jPasswordField1.setText("Password");
        jPasswordField1.setForeground(Color.GRAY);
        jPasswordField1.setEchoChar((char) 0); // placeholder tampil normal

        jPasswordField1.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String pwd = String.valueOf(jPasswordField1.getPassword());
                if (pwd.equals("Password")) {
                    jPasswordField1.setText("");      // hapus placeholder
                    jPasswordField1.setForeground(Color.BLACK);
                    jPasswordField1.setEchoChar('*'); // sekarang input jadi bintang
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                String pwd = String.valueOf(jPasswordField1.getPassword());
                if (pwd.isEmpty()) {
                    jPasswordField1.setText("Password");
                    jPasswordField1.setForeground(Color.GRAY);
                    jPasswordField1.setEchoChar((char) 0); // placeholder normal
                }
            }
        });

        jPasswordField1.addActionListener(e -> {
            String username = jTextField3.getText();
            String password = String.valueOf(jPasswordField1.getPassword());

            // Validasi input tidak boleh kosong
            if (username.isEmpty() || username.equals("Username")) {
                JOptionPane.showMessageDialog(this, "Username tidak boleh kosong!",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.isEmpty() || password.equals("Password")) {
                JOptionPane.showMessageDialog(this, "Password tidak boleh kosong!",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Logika untuk masuk ke MainFrame
            String USERNAME_BENAR = "Dede";
            String PASSWORD_BENAR = "123";

            if (username.equals(USERNAME_BENAR) && password.equals(PASSWORD_BENAR)) {
                JOptionPane.showMessageDialog(this, "Login berhasil! Selamat datang, " + username,
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);

                // Buka MainFrame
                try {
                    new MainFrame().setVisible(true);
                    this.dispose(); // tutup form login
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error buka MainFrame: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah!",
                        "Login Gagal", JOptionPane.ERROR_MESSAGE);

                // Clear password
                jPasswordField1.setText("Password");
                jPasswordField1.setForeground(Color.GRAY);
                jPasswordField1.setEchoChar((char) 0);
                jTextField3.requestFocus();
            }
        });

    } //ini tutup

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jTextField3 = new javax.swing.JTextField();
        jPasswordField1 = new javax.swing.JPasswordField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Login");
        setMaximumSize(new java.awt.Dimension(500, 200));
        setResizable(false);

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setMaximumSize(new java.awt.Dimension(200, 200));
        jPanel1.setMinimumSize(new java.awt.Dimension(200, 200));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setMaximumSize(new java.awt.Dimension(200, 200));
        jPanel2.setMinimumSize(new java.awt.Dimension(200, 200));
        jPanel2.setPreferredSize(new java.awt.Dimension(200, 200));
        jPanel2.setLayout(new java.awt.GridBagLayout());

        jLabel1.setBackground(new java.awt.Color(153, 51, 255));
        jLabel1.setIcon(new FlatSVGIcon("resources/images/logo_cat.svg"));
        jLabel1.setPreferredSize(new java.awt.Dimension(150, 150));
        jPanel2.add(jLabel1, new java.awt.GridBagConstraints());

        jPanel1.add(jPanel2, java.awt.BorderLayout.LINE_START);

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setMaximumSize(new java.awt.Dimension(300, 200));
        jPanel4.setMinimumSize(new java.awt.Dimension(300, 200));
        jPanel4.setPreferredSize(new java.awt.Dimension(300, 200));
        jPanel4.setLayout(null);

        jTextField3.setText("Username");
        jTextField3.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1)));
        jTextField3.setSelectionColor(new java.awt.Color(60, 131, 197));
        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });
        jPanel4.add(jTextField3);
        jTextField3.setBounds(53, 82, 231, 25);

        jPasswordField1.setText("Password");
        jPasswordField1.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1)));
        jPasswordField1.setSelectionColor(new java.awt.Color(60, 131, 197));
        jPanel4.add(jPasswordField1);
        jPasswordField1.setBounds(53, 117, 231, 25);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/icon_username.png"))); // NOI18N
        jPanel4.add(jLabel2);
        jLabel2.setBounds(16, 82, 25, 25);

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/icon_password.png"))); // NOI18N
        jLabel3.setText("jLabel3");
        jPanel4.add(jLabel3);
        jLabel3.setBounds(16, 117, 25, 25);

        jLabel4.setText("Selamat Datang!");
        jPanel4.add(jLabel4);
        jLabel4.setBounds(18, 52, 110, 20);

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/bg_login.png"))); // NOI18N
        jLabel5.setText("Background");
        jLabel5.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        jPanel4.add(jLabel5);
        jLabel5.setBounds(0, 0, 300, 200);

        jPanel1.add(jPanel4, java.awt.BorderLayout.LINE_END);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                FormLogin dialog = new FormLogin(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JTextField jTextField3;
    // End of variables declaration//GEN-END:variables
}
