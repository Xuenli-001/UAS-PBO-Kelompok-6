package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.*;
import model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import util.IDGenerator;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */

//Styling + Logic
public class FormTransaksiLayanan extends javax.swing.JPanel {

    private javax.swing.JPopupMenu popupMenu;
    private javax.swing.JList<String> suggestionList;
    private javax.swing.DefaultListModel<String> listModel;
    
    private List<Layanan> daftarLayananDb;
    private List<Pelanggan> daftarPelangganDb;
    private List<Hewan> daftarHewanDb;
    
    private BigDecimal totalAmount;
private void clearTextFields() {
    txtfieldUntukIDLayanan.setText("");
    textFieldUntukIDTransaksi.setText("");
    textFielduntukIDLayanan.setText("");
    textFieldIDHewan.setText("");
}
    public FormTransaksiLayanan() {
        initComponents();
        setupSuggestionPopup();
        setupTableColumns();
        setupTableActions();
        setupBayarListener();
        setupButtonListeners();
        totalAmount = BigDecimal.ZERO;
        loadAllData();
    }
private void loadAllData() {
        loadLayananData();
        loadPelangganData();
        loadHewanData();
    }
private void setupButtonListeners() {
    btnTambahdaritextfieldketabel.addActionListener(e -> tambahLayananKeTable());
    btnBatalTextFieldHapus.addActionListener(e -> clearTextFields());
}
    private void loadLayananData() {
        try {
            LayananDAO dao = new LayananDAO();
            daftarLayananDb = dao.getAllLayanan();
            System.out.println("✓ Loaded " + daftarLayananDb.size() + " layanan");
        } catch (Exception e) {
            System.out.println("✗ Error load layanan: " + e.getMessage());
            daftarLayananDb = new java.util.ArrayList<>();
        }
    }

    private void loadPelangganData() {
        try {
            PelangganDAO dao = new PelangganDAO();
            daftarPelangganDb = dao.getAllPelanggan();
            System.out.println("✓ Loaded " + daftarPelangganDb.size() + " pelanggan");
        } catch (Exception e) {
            System.out.println("✗ Error load pelanggan: " + e.getMessage());
            daftarPelangganDb = new java.util.ArrayList<>();
        }
    }

    private void loadHewanData() {
        try {
            HewanDAO dao = new HewanDAO();
            daftarHewanDb = dao.getAllHewan();
            System.out.println("✓ Loaded " + daftarHewanDb.size() + " hewan");
        } catch (Exception e) {
            System.out.println("✗ Error load hewan: " + e.getMessage());
            daftarHewanDb = new java.util.ArrayList<>();
        }
    }
    
private void setupSuggestionPopup() {
        popupMenu = new javax.swing.JPopupMenu();
        popupMenu.setFocusable(false);
        popupMenu.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 180, 180), 1),
                javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        listModel = new javax.swing.DefaultListModel<>();
        suggestionList = new javax.swing.JList<>(listModel);
        suggestionList.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        suggestionList.setFont(new java.awt.Font("Segoe UI", 0, 12));
        suggestionList.setBackground(java.awt.Color.WHITE);
        suggestionList.setSelectionBackground(new java.awt.Color(230, 240, 255));
        suggestionList.setSelectionForeground(java.awt.Color.BLACK);
        suggestionList.setFixedCellHeight(40);
        suggestionList.setFocusable(false);

        suggestionList.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    javax.swing.JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                javax.swing.JLabel label = (javax.swing.JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 15, 8, 15));
                String text = value.toString();
                if (text.startsWith("[L]")) {
                    label.setIcon(new FlatSVGIcon("resources/images/icon_layanan.svg", 16, 16));
                    label.setText(text.substring(3).trim());
                }
                label.setIconTextGap(10);
                if (isSelected) {
                    label.setBackground(new java.awt.Color(230, 240, 255));
                    label.setForeground(java.awt.Color.BLACK);
                } else {
                    label.setBackground(java.awt.Color.WHITE);
                    label.setForeground(new java.awt.Color(60, 60, 60));
                }
                return label;
            }
        });
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(suggestionList);
        scrollPane.setPreferredSize(new java.awt.Dimension(300, 250));
        scrollPane.setBorder(null);
        scrollPane.setFocusable(false);
        popupMenu.add(scrollPane);

        // Mouse listener untuk suggestion list
        suggestionList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                int index = suggestionList.locationToIndex(evt.getPoint());
                if (index >= 0) {
                    String selected = listModel.getElementAt(index);
String idLayanan = "";
for (Layanan l : daftarLayananDb) {
    String namaLayanan = selected.replaceFirst("^\\[L\\]\\s*", "").split(" - Rp")[0].trim();
    if (l.getJenisLayanan().equalsIgnoreCase(namaLayanan)) {
        idLayanan = l.getIdLayanan();
        break;
    }
}
popupMenu.setVisible(false);
textFielduntukIDLayanan.setText(idLayanan);
searchBar.setText("");
btnTambahdaritextfieldketabel.requestFocus();
                }
            }
        });
        
        // Keyboard listener untuk suggestion list (Enter key)
        suggestionList.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    int index = suggestionList.getSelectedIndex();
                    if (index >= 0) {
                        String selected = listModel.getElementAt(index);
String idLayanan = "";
for (Layanan l : daftarLayananDb) {
    String namaLayanan = selected.replaceFirst("^\\[L\\]\\s*", "").split(" - Rp")[0].trim();
    if (l.getJenisLayanan().equalsIgnoreCase(namaLayanan)) {
        idLayanan = l.getIdLayanan();
        break;
    }
}
popupMenu.setVisible(false);
textFielduntukIDLayanan.setText(idLayanan);
searchBar.setText("");
btnTambahdaritextfieldketabel.requestFocus();
                    }
                }
            }
        });
    }

private void tambahLayananKeTable() {
    // Ambil input dari text fields
    String idTLayanan = txtfieldUntukIDLayanan.getText().trim();
    String idTransaksi = textFieldUntukIDTransaksi.getText().trim();
    String idLayanan = textFielduntukIDLayanan.getText().trim();
    String idHewan = textFieldIDHewan.getText().trim();
    
    // Validasi input
    if (idTLayanan.isEmpty() || idTransaksi.isEmpty() || 
        idLayanan.isEmpty() || idHewan.isEmpty()) {
        JOptionPane.showMessageDialog(this, 
            "Semua field harus diisi!",
            "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    // Cari layanan di database untuk mendapatkan nama dan biaya
    Layanan layanan = null;
    for (Layanan l : daftarLayananDb) {
        if (l.getIdLayanan().equalsIgnoreCase(idLayanan)) {
            layanan = l;
            break;
        }
    }
    
    if (layanan == null) {
        JOptionPane.showMessageDialog(this, 
            "ID Layanan '" + idLayanan + "' tidak ditemukan!",
            "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    // Validasi ID Hewan
    if (!validateHewan(idHewan)) {
        JOptionPane.showMessageDialog(this, 
            "ID Hewan '" + idHewan + "' tidak ditemukan!",
            "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    DefaultTableModel model = (DefaultTableModel) tableLayanan.getModel();
    
    // Cek duplikasi ID TLayanan
    for (int i = 0; i < model.getRowCount(); i++) {
        String existingId = (String) model.getValueAt(i, 0);
        if (existingId.equals(idTLayanan)) {
            JOptionPane.showMessageDialog(this, 
                "ID TLayanan '" + idTLayanan + "' sudah ada!",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
    }
    
    // Tambahkan ke table
    model.addRow(new Object[]{
        idTLayanan,
        idTransaksi,
        idLayanan,
        layanan.getJenisLayanan(),
        idHewan,
        new Timestamp(System.currentTimeMillis()),
        null,
        layanan.getBiaya(),
        "Delete"
    });
    
    updateTotal();
    clearTextFields();
    labelShowData.setText("<html><b style='color:green;'>✓ " + 
        layanan.getJenisLayanan() + " ditambahkan</b></html>");
}




private void setupTableColumns() {
        tableLayanan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        tableLayanan.getTableHeader().setOpaque(false);
        tableLayanan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tableLayanan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tableLayanan.setRowHeight(30);
        
        // Set column widths
        tableLayanan.getColumnModel().getColumn(0).setPreferredWidth(100); // ID TLayanan
        tableLayanan.getColumnModel().getColumn(1).setPreferredWidth(100); // ID Transaksi
        tableLayanan.getColumnModel().getColumn(2).setPreferredWidth(100); // ID Layanan
        tableLayanan.getColumnModel().getColumn(3).setPreferredWidth(150); // Nama Layanan
        tableLayanan.getColumnModel().getColumn(4).setPreferredWidth(100); // ID Hewan
        tableLayanan.getColumnModel().getColumn(5).setPreferredWidth(120); // Tanggal Masuk
        tableLayanan.getColumnModel().getColumn(6).setPreferredWidth(120); // Tanggal Keluar
        tableLayanan.getColumnModel().getColumn(7).setPreferredWidth(100); // Subtotal
        tableLayanan.getColumnModel().getColumn(8).setPreferredWidth(80);  // Delete
        
        // Kolom 4 (ID Hewan) editable
        tableLayanan.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(new JTextField()));
    }

    private void setupTableActions() {
        tableLayanan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableLayanan.rowAtPoint(evt.getPoint());
                int col = tableLayanan.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 8) { // Delete column
                    deleteLayanan(row);
                }
            }
        });
    }

    private void deleteLayanan(int row) {
        DefaultTableModel model = (DefaultTableModel) tableLayanan.getModel();
        String namaLayanan = (String) model.getValueAt(row, 3);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Hapus layanan '" + namaLayanan + "'?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            model.removeRow(row);
            updateTotal();
            labelShowData.setText("<html><b style='color:orange;'>⚠ " + namaLayanan + " dihapus</b></html>");
        }
    }

    private void setupBayarListener() {
        bayarTextField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calculateKembalian();
            }
        });
    }

    private void updateTotal() {
        DefaultTableModel model = (DefaultTableModel) tableLayanan.getModel();
        totalAmount = BigDecimal.ZERO;

        for (int i = 0; i < model.getRowCount(); i++) {
            BigDecimal biaya = (BigDecimal) model.getValueAt(i, 7);
            if (biaya != null) {
                totalAmount = totalAmount.add(biaya);
            }
        }

        totalTextField.setText("Rp " + String.format("%,.0f", totalAmount));
        calculateKembalian();
    }

    private void calculateKembalian() {
        try {
            String bayarStr = bayarTextField.getText().replaceAll("[^0-9]", "");
            if (bayarStr.isEmpty()) {
                kembalianTextField.setText("");
                return;
            }
            BigDecimal bayar = new BigDecimal(bayarStr);
            BigDecimal kembalian = bayar.subtract(totalAmount);
            
            if (kembalian.compareTo(BigDecimal.ZERO) < 0) {
                kembalianTextField.setText("-Rp " + String.format("%,.0f", kembalian.abs()));
                kembalianTextField.setForeground(new Color(255, 0, 0));
            } else {
                kembalianTextField.setText("Rp " + String.format("%,.0f", kembalian));
                kembalianTextField.setForeground(new Color(0, 0, 0));
            }
        } catch (Exception e) {
            kembalianTextField.setText("Error");
        }
    }
    
    private boolean validatePelanggan(String idPelanggan) {
        for (Pelanggan p : daftarPelangganDb) {
            if (p.getIdPelanggan().equalsIgnoreCase(idPelanggan)) {
                return true;
            }
        }
        return false;
    }

    private boolean validateHewan(String idHewan) {
        for (Hewan h : daftarHewanDb) {
            if (h.getIdHewan().equalsIgnoreCase(idHewan)) {
                return true;
            }
        }
        return false;
    }

    private void selesaiTransaksi() {
    DefaultTableModel model = (DefaultTableModel) tableLayanan.getModel();
    
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Tambahkan layanan terlebih dahulu!",
                "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    // Cek pembayaran
    String bayarStr = bayarTextField.getText().replaceAll("[^0-9]", "");
    if (bayarStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Masukkan jumlah pembayaran!",
                "Warning", JOptionPane.WARNING_MESSAGE);
        bayarTextField.requestFocus();
        return;
    }
    
    BigDecimal bayar = new BigDecimal(bayarStr);
    if (bayar.compareTo(totalAmount) < 0) {
        JOptionPane.showMessageDialog(this, 
            "Uang tidak cukup!\nTotal: Rp " + String.format("%,.0f", totalAmount) + 
            "\nBayar: Rp " + String.format("%,.0f", bayar),
            "Warning", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    try {
        // Ambil ID Transaksi dan ID Pelanggan dari baris pertama table
        String idTransaksi = (String) model.getValueAt(0, 1);
        
        // Cari ID Pelanggan dari ID Hewan di baris pertama
        String idHewanPertama = (String) model.getValueAt(0, 4);
        String idPelanggan = null;
        
        for (Hewan h : daftarHewanDb) {
            if (h.getIdHewan().equalsIgnoreCase(idHewanPertama)) {
                idPelanggan = h.getIdPelanggan();
                break;
            }
        }
        
        if (idPelanggan == null) {
            JOptionPane.showMessageDialog(this,
                    "Error: ID Pelanggan tidak ditemukan dari hewan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Simpan transaksi utama
        TransaksiDAO transaksiDAO = new TransaksiDAO();
        Timestamp tanggalTransaksi = new Timestamp(System.currentTimeMillis());
        Transaksi transaksi = new Transaksi(idTransaksi, idPelanggan, tanggalTransaksi, totalAmount);
        
//        if (!transaksiDAO.tambahTransaksi(transaksi)) {
//            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi!",
//                    "Error", JOptionPane.ERROR_MESSAGE);
//            return;
//        }
        
        // Simpan semua detail layanan
        TransaksiLayananDAO transaksiLayananDAO = new TransaksiLayananDAO();
        
        for (int i = 0; i < model.getRowCount(); i++) {
            String idTLayanan = (String) model.getValueAt(i, 0);
            String idLayanan = (String) model.getValueAt(i, 2);
            String idHewan = (String) model.getValueAt(i, 4);
            Timestamp tanggalMasuk = (Timestamp) model.getValueAt(i, 5);
            Timestamp tanggalKeluar = (Timestamp) model.getValueAt(i, 6);
            BigDecimal subtotal = (BigDecimal) model.getValueAt(i, 7);
            
            TransaksiLayanan tl = new TransaksiLayanan(
                idTLayanan, idTransaksi, idLayanan, idHewan,
                tanggalMasuk, tanggalKeluar, subtotal
            );
            
            if (!transaksiLayananDAO.tambahTransaksiLayanan(tl)) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan detail layanan!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        BigDecimal kembalian = bayar.subtract(totalAmount);
        JOptionPane.showMessageDialog(this,
                "✓ TRANSAKSI BERHASIL!\n\n" +
                "ID Transaksi: " + idTransaksi + "\n" +
                "Pelanggan: " + idPelanggan + "\n" +
                "Total: Rp " + String.format("%,.0f", totalAmount) + "\n" +
                "Bayar: Rp " + String.format("%,.0f", bayar) + "\n" +
                "Kembalian: Rp " + String.format("%,.0f", kembalian),
                "Sukses", JOptionPane.INFORMATION_MESSAGE);
        
        resetForm();
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}    private void batalkanTransaksi() {
    if (tableLayanan.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Tabel sudah kosong!",
                "Info", JOptionPane.INFORMATION_MESSAGE);
        return;
    }
    
    int confirm = JOptionPane.showConfirmDialog(this, 
        "Hapus semua data di tabel?",
        "Konfirmasi", JOptionPane.YES_NO_OPTION);
        
    if (confirm == JOptionPane.YES_OPTION) {
        DefaultTableModel model = (DefaultTableModel) tableLayanan.getModel();
        model.setRowCount(0);
        updateTotal();
        labelShowData.setText("<html><b style='color:orange;'>⚠ Semua data dihapus</b></html>");
    }
}
private void resetForm() {
    DefaultTableModel model = (DefaultTableModel) tableLayanan.getModel();
    model.setRowCount(0);
    totalAmount = BigDecimal.ZERO;
    totalTextField.setText("");
    bayarTextField.setText("");
    kembalianTextField.setText("");
    searchBar.setText("Search");
    searchBar.setForeground(Color.GRAY);
    
    // Tambahkan ini:
    clearTextFields();
    
    labelShowData.setText("");
}
    // Empty method - dari GUI Builder
    // Empty method - dari GUI Builder
    // Empty method - dari GUI Builder
    // Empty method - dari GUI Builder
    // Event handler methods - jangan dihapus, ini dari GUI Builder

    // Sisanya adalah kode yang di-generate oleh GUI Builder
    // Jangan ubah bagian initComponents() dan variable declarations

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        bungkusAtas = new javax.swing.JPanel();
        wrapperHeader = new javax.swing.JPanel();
        containerDetailPanel = new javax.swing.JPanel();
        detailPanel = new javax.swing.JLabel();
        containerUltilites = new javax.swing.JPanel();
        containerSearch = new javax.swing.JPanel();
        wrapperSearch = new javax.swing.JPanel();
        searchBar = new javax.swing.JTextField();
        buttonSearch = new javax.swing.JButton();
        labelShowData = new javax.swing.JLabel();
        containerDetail1 = new javax.swing.JPanel();
        body1 = new javax.swing.JPanel();
        IdPelanggan = new javax.swing.JLabel();
        txtfieldUntukIDLayanan = new javax.swing.JTextField();
        labelNama = new javax.swing.JLabel();
        textFieldUntukIDTransaksi = new javax.swing.JTextField();
        labelAlamat = new javax.swing.JLabel();
        textFielduntukIDLayanan = new javax.swing.JTextField();
        labelNoTelp = new javax.swing.JLabel();
        textFieldIDHewan = new javax.swing.JTextField();
        btnTambahdaritextfieldketabel = new javax.swing.JButton();
        btnBatalTextFieldHapus = new javax.swing.JButton();
        containerContent = new javax.swing.JPanel();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tableLayanan = new javax.swing.JTable();
        containerDetail = new javax.swing.JPanel();
        body = new javax.swing.JPanel();
        wrapperDetail = new javax.swing.JPanel();
        totalTextField = new javax.swing.JTextField();
        bayarTextField = new javax.swing.JTextField();
        kembalianTextField = new javax.swing.JTextField();
        totalLabel = new javax.swing.JLabel();
        bayarLabel = new javax.swing.JLabel();
        kembalianLabel = new javax.swing.JLabel();
        btnBatalkanTransaksi = new javax.swing.JButton();
        btnSelesaikanTransaksi = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 153, 153));
        setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 1, 1, new java.awt.Color(180, 180, 180)));
        setMaximumSize(new java.awt.Dimension(1720, 1080));
        setMinimumSize(new java.awt.Dimension(1720, 1080));
        setPreferredSize(new java.awt.Dimension(1720, 1080));
        setLayout(new java.awt.BorderLayout());

        bungkusAtas.setMaximumSize(new java.awt.Dimension(100, 160));
        bungkusAtas.setMinimumSize(new java.awt.Dimension(100, 160));
        bungkusAtas.setPreferredSize(new java.awt.Dimension(100, 160));
        bungkusAtas.setLayout(new java.awt.BorderLayout());

        wrapperHeader.setMaximumSize(new java.awt.Dimension(1720, 100));
        wrapperHeader.setMinimumSize(new java.awt.Dimension(1720, 100));
        wrapperHeader.setName(""); // NOI18N
        wrapperHeader.setPreferredSize(new java.awt.Dimension(1720, 100));
        wrapperHeader.setRequestFocusEnabled(false);
        wrapperHeader.setLayout(new java.awt.BorderLayout());

        containerDetailPanel.setBackground(new java.awt.Color(102, 102, 255));
        containerDetailPanel.setMaximumSize(new java.awt.Dimension(150, 50));
        containerDetailPanel.setMinimumSize(new java.awt.Dimension(200, 50));
        containerDetailPanel.setOpaque(false);
        containerDetailPanel.setPreferredSize(new java.awt.Dimension(200, 50));
        containerDetailPanel.setLayout(new java.awt.BorderLayout());

        detailPanel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        detailPanel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_transaksi.svg"));
        detailPanel.setText("TRANSAKSI - LAYANAN");
        detailPanel.setIconTextGap(10);
        detailPanel.setMaximumSize(new java.awt.Dimension(150, 50));
        detailPanel.setMinimumSize(new java.awt.Dimension(150, 50));
        detailPanel.setPreferredSize(new java.awt.Dimension(150, 50));
        containerDetailPanel.add(detailPanel, java.awt.BorderLayout.CENTER);

        wrapperHeader.add(containerDetailPanel, java.awt.BorderLayout.WEST);

        containerUltilites.setBackground(new java.awt.Color(255, 204, 102));
        containerUltilites.setMaximumSize(new java.awt.Dimension(930, 100));
        containerUltilites.setMinimumSize(new java.awt.Dimension(930, 100));
        containerUltilites.setOpaque(false);
        containerUltilites.setPreferredSize(new java.awt.Dimension(930, 100));
        containerUltilites.setLayout(new java.awt.BorderLayout());

        containerSearch.setBackground(new java.awt.Color(204, 255, 153));
        containerSearch.setMaximumSize(new java.awt.Dimension(930, 100));
        containerSearch.setMinimumSize(new java.awt.Dimension(930, 100));
        containerSearch.setName(""); // NOI18N
        containerSearch.setOpaque(false);
        containerSearch.setPreferredSize(new java.awt.Dimension(930, 100));
        containerSearch.setRequestFocusEnabled(false);
        containerSearch.setLayout(new java.awt.BorderLayout());

        wrapperSearch.setMaximumSize(new java.awt.Dimension(250, 25));
        wrapperSearch.setMinimumSize(new java.awt.Dimension(250, 100));
        wrapperSearch.setOpaque(false);
        wrapperSearch.setPreferredSize(new java.awt.Dimension(250, 100));
        wrapperSearch.setLayout(new java.awt.GridBagLayout());

        searchBar.setText("Search");
        searchBar.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(180, 180, 180)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        searchBar.setMaximumSize(new java.awt.Dimension(150, 25));
        searchBar.setMinimumSize(new java.awt.Dimension(150, 25));
        searchBar.setPreferredSize(new java.awt.Dimension(200, 25));
        searchBar.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                searchBarFocusGained(evt);
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                searchBarFocusLost(evt);
            }
        });
        searchBar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchBarActionPerformed(evt);
            }
        });
        searchBar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchBarKeyReleased(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(0, -10, 0, 0);
        wrapperSearch.add(searchBar, gridBagConstraints);

        buttonSearch.setIcon(new FlatSVGIcon("resources/images/icon_search.svg"));
        buttonSearch.setBorderPainted(false);
        buttonSearch.setContentAreaFilled(false);
        buttonSearch.setFocusPainted(false);
        buttonSearch.setMaximumSize(new java.awt.Dimension(25, 25));
        buttonSearch.setMinimumSize(new java.awt.Dimension(25, 25));
        buttonSearch.setPreferredSize(new java.awt.Dimension(25, 25));
        buttonSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                buttonSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(0, 10, 0, 0);
        wrapperSearch.add(buttonSearch, gridBagConstraints);

        containerSearch.add(wrapperSearch, java.awt.BorderLayout.EAST);

        labelShowData.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        labelShowData.setMaximumSize(new java.awt.Dimension(680, 100));
        labelShowData.setMinimumSize(new java.awt.Dimension(680, 100));
        labelShowData.setPreferredSize(new java.awt.Dimension(680, 100));
        containerSearch.add(labelShowData, java.awt.BorderLayout.WEST);

        containerUltilites.add(containerSearch, java.awt.BorderLayout.NORTH);

        wrapperHeader.add(containerUltilites, java.awt.BorderLayout.EAST);

        bungkusAtas.add(wrapperHeader, java.awt.BorderLayout.NORTH);

        containerDetail1.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        containerDetail1.setMaximumSize(new java.awt.Dimension(1720, 60));
        containerDetail1.setMinimumSize(new java.awt.Dimension(1720, 60));
        containerDetail1.setPreferredSize(new java.awt.Dimension(1720, 60));
        containerDetail1.setLayout(new java.awt.BorderLayout());

        body1.setMaximumSize(new java.awt.Dimension(1550, 60));
        body1.setMinimumSize(new java.awt.Dimension(1550, 60));
        body1.setPreferredSize(new java.awt.Dimension(1550, 60));
        body1.setRequestFocusEnabled(false);
        body1.setLayout(new java.awt.GridBagLayout());

        IdPelanggan.setText("ID TLayanan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(IdPelanggan, gridBagConstraints);

        txtfieldUntukIDLayanan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        txtfieldUntukIDLayanan.setMaximumSize(new java.awt.Dimension(100, 30));
        txtfieldUntukIDLayanan.setMinimumSize(new java.awt.Dimension(100, 30));
        txtfieldUntukIDLayanan.setPreferredSize(new java.awt.Dimension(100, 30));
        txtfieldUntukIDLayanan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtfieldUntukIDLayananActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(txtfieldUntukIDLayanan, gridBagConstraints);

        labelNama.setText("ID Transaksi");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelNama, gridBagConstraints);

        textFieldUntukIDTransaksi.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldUntukIDTransaksi.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldUntukIDTransaksi.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldUntukIDTransaksi.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldUntukIDTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldUntukIDTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFieldUntukIDTransaksi, gridBagConstraints);

        labelAlamat.setText("ID Layanan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelAlamat, gridBagConstraints);

        textFielduntukIDLayanan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFielduntukIDLayanan.setMaximumSize(new java.awt.Dimension(100, 30));
        textFielduntukIDLayanan.setMinimumSize(new java.awt.Dimension(100, 30));
        textFielduntukIDLayanan.setPreferredSize(new java.awt.Dimension(300, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFielduntukIDLayanan, gridBagConstraints);

        labelNoTelp.setText("ID Hewan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(labelNoTelp, gridBagConstraints);

        textFieldIDHewan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldIDHewan.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldIDHewan.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldIDHewan.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldIDHewan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDHewanActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(textFieldIDHewan, gridBagConstraints);

        btnTambahdaritextfieldketabel.setBackground(new java.awt.Color(153, 255, 153));
        btnTambahdaritextfieldketabel.setText("Tambah");
        btnTambahdaritextfieldketabel.setBorder(null);
        btnTambahdaritextfieldketabel.setMaximumSize(new java.awt.Dimension(75, 30));
        btnTambahdaritextfieldketabel.setMinimumSize(new java.awt.Dimension(75, 30));
        btnTambahdaritextfieldketabel.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body1.add(btnTambahdaritextfieldketabel, gridBagConstraints);

        btnBatalTextFieldHapus.setBackground(new java.awt.Color(255, 102, 102));
        btnBatalTextFieldHapus.setText("Batal");
        btnBatalTextFieldHapus.setBorder(null);
        btnBatalTextFieldHapus.setMaximumSize(new java.awt.Dimension(75, 30));
        btnBatalTextFieldHapus.setMinimumSize(new java.awt.Dimension(75, 30));
        btnBatalTextFieldHapus.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body1.add(btnBatalTextFieldHapus, gridBagConstraints);

        containerDetail1.add(body1, java.awt.BorderLayout.CENTER);

        bungkusAtas.add(containerDetail1, java.awt.BorderLayout.SOUTH);

        add(bungkusAtas, java.awt.BorderLayout.NORTH);

        containerContent.setMaximumSize(new java.awt.Dimension(1720, 820));
        containerContent.setMinimumSize(new java.awt.Dimension(1720, 820));
        containerContent.setPreferredSize(new java.awt.Dimension(1720, 820));
        containerContent.setLayout(new java.awt.BorderLayout());

        containerTable.setMaximumSize(new java.awt.Dimension(1720, 780));
        containerTable.setMinimumSize(new java.awt.Dimension(1720, 780));
        containerTable.setPreferredSize(new java.awt.Dimension(1720, 780));
        containerTable.setLayout(new java.awt.BorderLayout());

        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0))));
        scrollPane.setMaximumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setMinimumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setPreferredSize(new java.awt.Dimension(1720, 980));

        tableLayanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID TLayanan", "ID Transaksi", "ID Layanan", "Nama Layanan", "ID Hewan", "Tanggal Masuk", "Tanggal Keluar", "Subtotal", "Delete"
            }
        ));
        tableLayanan.setGridColor(new java.awt.Color(255, 255, 255));
        tableLayanan.setMaximumSize(new java.awt.Dimension(1720, 900));
        tableLayanan.setMinimumSize(new java.awt.Dimension(1720, 900));
        tableLayanan.setPreferredSize(new java.awt.Dimension(1720, 900));
        tableLayanan.setRowHeight(30);
        tableLayanan.getTableHeader().setResizingAllowed(false);
        tableLayanan.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tableLayanan);
        tableLayanan.getAccessibleContext().setAccessibleName("");
        tableLayanan.getAccessibleContext().setAccessibleDescription("");

        containerTable.add(scrollPane, java.awt.BorderLayout.CENTER);

        containerContent.add(containerTable, java.awt.BorderLayout.CENTER);

        containerDetail.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        containerDetail.setMaximumSize(new java.awt.Dimension(1720, 100));
        containerDetail.setMinimumSize(new java.awt.Dimension(1720, 100));
        containerDetail.setPreferredSize(new java.awt.Dimension(1720, 100));
        containerDetail.setLayout(new java.awt.BorderLayout());

        body.setMaximumSize(new java.awt.Dimension(200, 100));
        body.setMinimumSize(new java.awt.Dimension(200, 100));
        body.setPreferredSize(new java.awt.Dimension(200, 100));
        body.setLayout(new java.awt.BorderLayout());

        wrapperDetail.setBackground(new java.awt.Color(255, 204, 0));
        wrapperDetail.setToolTipText("");
        wrapperDetail.setMaximumSize(new java.awt.Dimension(700, 200));
        wrapperDetail.setMinimumSize(new java.awt.Dimension(700, 200));
        wrapperDetail.setOpaque(false);
        wrapperDetail.setPreferredSize(new java.awt.Dimension(510, 200));
        wrapperDetail.setLayout(new java.awt.GridBagLayout());

        totalTextField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        totalTextField.setMaximumSize(new java.awt.Dimension(180, 30));
        totalTextField.setMinimumSize(new java.awt.Dimension(180, 30));
        totalTextField.setPreferredSize(new java.awt.Dimension(180, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(totalTextField, gridBagConstraints);

        bayarTextField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        bayarTextField.setMaximumSize(new java.awt.Dimension(180, 30));
        bayarTextField.setMinimumSize(new java.awt.Dimension(180, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(bayarTextField, gridBagConstraints);

        kembalianTextField.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        kembalianTextField.setMaximumSize(new java.awt.Dimension(180, 30));
        kembalianTextField.setMinimumSize(new java.awt.Dimension(180, 30));
        kembalianTextField.setPreferredSize(new java.awt.Dimension(180, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_END;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(kembalianTextField, gridBagConstraints);

        totalLabel.setText("Total");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(totalLabel, gridBagConstraints);

        bayarLabel.setText("Bayar");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(bayarLabel, gridBagConstraints);

        kembalianLabel.setText("Kembalian");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(kembalianLabel, gridBagConstraints);

        btnBatalkanTransaksi.setBackground(new java.awt.Color(255, 153, 153));
        btnBatalkanTransaksi.setText("Batalkan");
        btnBatalkanTransaksi.setBorderPainted(false);
        btnBatalkanTransaksi.setMaximumSize(new java.awt.Dimension(75, 30));
        btnBatalkanTransaksi.setMinimumSize(new java.awt.Dimension(75, 30));
        btnBatalkanTransaksi.setPreferredSize(new java.awt.Dimension(75, 30));
        btnBatalkanTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatalkanTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(btnBatalkanTransaksi, gridBagConstraints);

        btnSelesaikanTransaksi.setBackground(new java.awt.Color(153, 255, 153));
        btnSelesaikanTransaksi.setText("Selesai");
        btnSelesaikanTransaksi.setBorderPainted(false);
        btnSelesaikanTransaksi.setMaximumSize(new java.awt.Dimension(75, 30));
        btnSelesaikanTransaksi.setMinimumSize(new java.awt.Dimension(75, 30));
        btnSelesaikanTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSelesaikanTransaksiActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.FIRST_LINE_END;
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        wrapperDetail.add(btnSelesaikanTransaksi, gridBagConstraints);

        body.add(wrapperDetail, java.awt.BorderLayout.LINE_END);

        containerDetail.add(body, java.awt.BorderLayout.CENTER);

        containerContent.add(containerDetail, java.awt.BorderLayout.SOUTH);

        add(containerContent, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void searchBarFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusGained
        // TODO add your handling code here:
        if (searchBar.getText().equals("Search")) {
            searchBar.setText("");
            searchBar.setForeground(Color.BLACK);
        }
    }//GEN-LAST:event_searchBarFocusGained

    private void searchBarFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusLost
        // TODO add your handling code here:
        if (searchBar.getText().isEmpty()) {
            searchBar.setText("Search");
            searchBar.setForeground(Color.GRAY);
        }
        popupMenu.setVisible(false);
    }//GEN-LAST:event_searchBarFocusLost

    private void buttonSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSearchActionPerformed

        String keyword = searchBar.getText().trim();

        if (keyword == null || keyword.isEmpty() || keyword.equals("Search")) {
            labelShowData.setText("Masukkan nama layanan");
            return;
        }

        keyword = keyword.toLowerCase();
        StringBuilder result = new StringBuilder();

        try {
            result.append("<html>");

            // Search di LAYANAN
            LayananDAO layananDAO = new LayananDAO();
            List<Layanan> daftarLayanan = layananDAO.getAllLayanan();
            int countLayanan = 0;

            //result.append("<br><b style='color:black;'>LAYANAN:</b>");
            for (Layanan l : daftarLayanan) {
                if (l.getJenisLayanan().toLowerCase().contains(keyword)) {
                    result.append("<b style='color:black;'>LAYANAN:</b>");
                    result.append(" ID: <b>").append(l.getIdLayanan()).append("</b> | ")
                            .append("Jenis: <b>").append(l.getJenisLayanan()).append("</b> | ")
                            .append("Biaya: <b>Rp ").append(String.format("%,.0f", l.getBiaya()))
                            .append("</b> | Ket: <b>").append(l.getKeterangan())
                            .append("</b><br>");
                    countLayanan++;
                }
            }

            if (countLayanan == 0) {
                result.append("<b style='color:black;'>LAYANAN:</b><i>Tidak ada layanan ditemukan</i>");
            }

            result.append("</html>");

            // Tampilkan di labelShowData
            labelShowData.setText(result.toString());

        } catch (Exception e) {
            labelShowData.setText("Error: " + e.getMessage());
            System.out.println("Error search: " + e.getMessage());
        }
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
        String keyword = searchBar.getText().trim();

        if (keyword == null || keyword.isEmpty() || keyword.equals("Search Layanan")) {
            popupMenu.setVisible(false);
            return;
        }

        keyword = keyword.toLowerCase();
        listModel.clear();

        try {
            for (Layanan l : daftarLayananDb) {
                if (l.getJenisLayanan().toLowerCase().contains(keyword)) {
                    String item = "[L] " + l.getJenisLayanan() + " - Rp "
                            + String.format("%,.0f", l.getBiaya());
                    listModel.addElement(item);
                }
            }

            if (listModel.size() > 0) {
                popupMenu.show(searchBar, 0, searchBar.getHeight() + 2);
            } else {
                popupMenu.setVisible(false);
            }
        } catch (Exception e) {
            System.out.println("Error search: " + e.getMessage());
            popupMenu.setVisible(false);
        }
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed

    }//GEN-LAST:event_searchBarActionPerformed

    private void btnSelesaikanTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSelesaikanTransaksiActionPerformed
    selesaiTransaksi();
    }//GEN-LAST:event_btnSelesaikanTransaksiActionPerformed

    private void btnBatalkanTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalkanTransaksiActionPerformed
           selesaiTransaksi();
    }//GEN-LAST:event_btnBatalkanTransaksiActionPerformed

    private void txtfieldUntukIDLayananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfieldUntukIDLayananActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtfieldUntukIDLayananActionPerformed

    private void textFieldUntukIDTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldUntukIDTransaksiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldUntukIDTransaksiActionPerformed

    private void textFieldIDHewanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldIDHewanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldIDHewanActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel IdPelanggan;
    private javax.swing.JLabel bayarLabel;
    private javax.swing.JTextField bayarTextField;
    private javax.swing.JPanel body;
    private javax.swing.JPanel body1;
    private javax.swing.JButton btnBatalTextFieldHapus;
    private javax.swing.JButton btnBatalkanTransaksi;
    private javax.swing.JButton btnSelesaikanTransaksi;
    private javax.swing.JButton btnTambahdaritextfieldketabel;
    private javax.swing.JPanel bungkusAtas;
    private javax.swing.JButton buttonSearch;
    private javax.swing.JPanel containerContent;
    private javax.swing.JPanel containerDetail;
    private javax.swing.JPanel containerDetail1;
    private javax.swing.JPanel containerDetailPanel;
    private javax.swing.JPanel containerSearch;
    private javax.swing.JPanel containerTable;
    private javax.swing.JPanel containerUltilites;
    private javax.swing.JLabel detailPanel;
    private javax.swing.JLabel kembalianLabel;
    private javax.swing.JTextField kembalianTextField;
    private javax.swing.JLabel labelAlamat;
    private javax.swing.JLabel labelNama;
    private javax.swing.JLabel labelNoTelp;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tableLayanan;
    private javax.swing.JTextField textFieldIDHewan;
    private javax.swing.JTextField textFieldUntukIDTransaksi;
    private javax.swing.JTextField textFielduntukIDLayanan;
    private javax.swing.JLabel totalLabel;
    private javax.swing.JTextField totalTextField;
    private javax.swing.JTextField txtfieldUntukIDLayanan;
    private javax.swing.JPanel wrapperDetail;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
