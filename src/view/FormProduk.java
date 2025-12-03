package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.ProdukDAO;
import model.Produk;
import util.IDGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.table.DefaultTableCellRenderer;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */

public class FormProduk extends javax.swing.JPanel {

    private ProdukDAO produkDAO;
    private DefaultTableModel tableModel;
    private boolean isEditMode = false;

    public FormProduk() {
        initComponents();
        btnBatal.putClientProperty("JButton.disabledText", Color.BLACK);

        produkDAO = new ProdukDAO();
        setupTable();
        setupButtonActions();
        setupSearchListener();
        loadProdukData();
        btnBatal.setEnabled(false);
    }

    private void setupTable() {
        // Update table model dengan kolom yang benar
        tableModel = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID Produk", "Nama Produk", "Jenis Produk", "Harga", "Stok", "Action"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Hanya kolom Action yang bisa diklik
            }
        };
        
        tablePelanggan.setModel(tableModel);
        tablePelanggan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        tablePelanggan.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        tablePelanggan.getTableHeader().setOpaque(false);
        tablePelanggan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tablePelanggan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tablePelanggan.setRowHeight(30);
        tablePelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Listener untuk select row
        tablePelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tablePelanggan.getSelectedRow();
                if (row >= 0) {
                    loadFormData(row);
                }
            }
        });
    }

    private void setupButtonActions() {
        // Action untuk button Tambah/Update
        btnTambah.addActionListener(evt -> {
            if (isEditMode) {
                updateProduk();
            } else {
                tambahProduk();
            }
        });

        // Action untuk button Batal
        btnBatal.addActionListener(evt -> clearForm());

        // Mouse listener untuk table (Delete button)
        tablePelanggan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tablePelanggan.rowAtPoint(evt.getPoint());
                int col = tablePelanggan.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 5) { // Kolom Action
                    deleteProduk(row);
                }
            }
        });
    }

    private void setupSearchListener() {
        searchBar.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (searchBar.getText().equals("Search")) {
                    searchBar.setText("");
                    searchBar.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchBar.getText().isEmpty()) {
                    searchBar.setText("Search");
                    searchBar.setForeground(Color.GRAY);
                }
            }
        });

        searchBar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchProduk();
            }
        });

        buttonSearch.addActionListener(evt -> searchProduk());
    }

    private void loadProdukData() {
        try {
            tableModel.setRowCount(0);
            List<Produk> daftar = produkDAO.getAllProduk();
            for (Produk p : daftar) {
                tableModel.addRow(new Object[]{
                    p.getIdProduk(),
                    p.getNamaProduk(),
                    p.getJenisProduk(),
                    "Rp " + String.format("%,.0f", p.getHarga()),
                    p.getStok(),
                    "Delete"
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error load data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFormData(int row) {
        textFieldID.setText((String) tableModel.getValueAt(row, 0));
        textFieldNama.setText((String) tableModel.getValueAt(row, 1));
        textFieldJenisP.setText((String) tableModel.getValueAt(row, 2));
        
        // Ambil harga tanpa "Rp" dan format
        String hargaStr = tableModel.getValueAt(row, 3).toString()
                .replace("Rp ", "")
                .replace(",", "")
                .replace(".", "");
        textFieldHarga.setText(hargaStr);
        
        textFieldStock.setText(tableModel.getValueAt(row, 4).toString());

        textFieldID.setEditable(true);
        btnTambah.setText("Update");
        btnBatal.setEnabled(true);
        isEditMode = true;
    }

    private void clearForm() {
        textFieldID.setText("");
        textFieldNama.setText("");
        textFieldJenisP.setText("");
        textFieldHarga.setText("");
        textFieldStock.setText("");
        textFieldID.setEditable(true);
        btnTambah.setText("Tambah");
        btnBatal.setEnabled(false);
        isEditMode = false;
        tablePelanggan.clearSelection();
        labelShowData.setText("");
    }

    private void tambahProduk() {
        // Ambil data dari form
        String id = textFieldID.getText().trim();
        String nama = textFieldNama.getText().trim();
        String jenis = textFieldJenisP.getText().trim();
        String hargaStr = textFieldHarga.getText().trim();
        String stokStr = textFieldStock.getText().trim();

        // Validasi input
        if (id.isEmpty() || nama.isEmpty() || jenis.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi harga (harus angka)
        BigDecimal harga;
        try {
            harga = new BigDecimal(hargaStr);
            if (harga.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Harga harus lebih dari 0!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi stok (harus angka)
        int stok;
        try {
            stok = Integer.parseInt(stokStr);
            if (stok < 0) {
                JOptionPane.showMessageDialog(this, "Stok tidak boleh negatif!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cek apakah ID sudah ada
        Produk existing = produkDAO.getProdukById(id);
        if (existing != null) {
            JOptionPane.showMessageDialog(this, "ID Produk sudah ada! Gunakan ID lain.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Buat object Produk
        Produk p = new Produk(id, nama, jenis, harga, stok);

        // Simpan ke database
        if (produkDAO.tambahProduk(p)) {
            JOptionPane.showMessageDialog(this, "✓ Produk berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadProdukData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan produk!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduk() {
        String id = textFieldID.getText().trim();
        String nama = textFieldNama.getText().trim();
        String jenis = textFieldJenisP.getText().trim();
        String hargaStr = textFieldHarga.getText().trim();
        String stokStr = textFieldStock.getText().trim();

        // Validasi input
        if (id.isEmpty() || nama.isEmpty() || jenis.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi harga
        BigDecimal harga;
        try {
            harga = new BigDecimal(hargaStr);
            if (harga.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Harga harus lebih dari 0!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validasi stok
        int stok;
        try {
            stok = Integer.parseInt(stokStr);
            if (stok < 0) {
                JOptionPane.showMessageDialog(this, "Stok tidak boleh negatif!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Produk p = new Produk(id, nama, jenis, harga, stok);

        if (produkDAO.updateProduk(p)) {
            JOptionPane.showMessageDialog(this, "✓ Produk berhasil diupdate!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadProdukData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate produk!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduk(int row) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus produk ini?\nPeringatan: Data transaksi terkait juga akan terpengaruh!",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String id = (String) tableModel.getValueAt(row, 0);

            if (produkDAO.deleteProduk(id)) {
                JOptionPane.showMessageDialog(this, "✓ Produk berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadProdukData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus produk!\nMungkin ada data transaksi yang terkait.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchProduk() {
        String keyword = searchBar.getText().trim();

        if (keyword.isEmpty() || keyword.equals("Search")) {
            loadProdukData();
            labelShowData.setText("");
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<Produk> daftar = produkDAO.getAllProduk();
            keyword = keyword.toLowerCase();
            int count = 0;

            for (Produk p : daftar) {
                if (p.getNamaProduk().toLowerCase().contains(keyword)
                        || p.getIdProduk().toLowerCase().contains(keyword)
                        || p.getJenisProduk().toLowerCase().contains(keyword)) {
                    tableModel.addRow(new Object[]{
                        p.getIdProduk(),
                        p.getNamaProduk(),
                        p.getJenisProduk(),
                        "Rp " + String.format("%,.0f", p.getHarga()),
                        p.getStok(),
                        "Delete"
                    });
                    count++;
                }
            }

            labelShowData.setText("<html><b style='color:black;'>" + count + " produk ditemukan</b></html>");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error search: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        wrapperHeader = new javax.swing.JPanel();
        containerDetailPanel = new javax.swing.JPanel();
        detailPanel = new javax.swing.JLabel();
        containerUltilites = new javax.swing.JPanel();
        containerSearch = new javax.swing.JPanel();
        wrapperSearch = new javax.swing.JPanel();
        searchBar = new javax.swing.JTextField();
        buttonSearch = new javax.swing.JButton();
        labelShowData = new javax.swing.JLabel();
        containerContent = new javax.swing.JPanel();
        containerDetail = new javax.swing.JPanel();
        body = new javax.swing.JPanel();
        IdProduk = new javax.swing.JLabel();
        textFieldID = new javax.swing.JTextField();
        labelNama = new javax.swing.JLabel();
        textFieldNama = new javax.swing.JTextField();
        labelAlamat = new javax.swing.JLabel();
        textFieldJenisP = new javax.swing.JTextField();
        labelNoTelp = new javax.swing.JLabel();
        textFieldHarga = new javax.swing.JTextField();
        labelStock = new javax.swing.JLabel();
        textFieldStock = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tablePelanggan = new javax.swing.JTable();

        setBackground(new java.awt.Color(255, 153, 153));
        setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 1, 1, new java.awt.Color(180, 180, 180)));
        setMaximumSize(new java.awt.Dimension(1720, 1080));
        setMinimumSize(new java.awt.Dimension(1720, 1080));
        setPreferredSize(new java.awt.Dimension(1720, 1080));
        setLayout(new java.awt.BorderLayout());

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
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_box.svg"));
        detailPanel.setText("PRODUK");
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

        add(wrapperHeader, java.awt.BorderLayout.PAGE_START);

        containerContent.setMaximumSize(new java.awt.Dimension(1720, 980));
        containerContent.setMinimumSize(new java.awt.Dimension(1720, 980));
        containerContent.setPreferredSize(new java.awt.Dimension(1720, 980));
        containerContent.setLayout(new java.awt.BorderLayout());

        containerDetail.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        containerDetail.setMaximumSize(new java.awt.Dimension(1720, 60));
        containerDetail.setMinimumSize(new java.awt.Dimension(1720, 60));
        containerDetail.setPreferredSize(new java.awt.Dimension(1720, 60));
        containerDetail.setLayout(new java.awt.BorderLayout());

        body.setMaximumSize(new java.awt.Dimension(1550, 60));
        body.setMinimumSize(new java.awt.Dimension(1550, 60));
        body.setPreferredSize(new java.awt.Dimension(1550, 60));
        body.setRequestFocusEnabled(false);
        body.setLayout(new java.awt.GridBagLayout());

        IdProduk.setText("ID Produk");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(IdProduk, gridBagConstraints);

        textFieldID.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldID.setMaximumSize(new java.awt.Dimension(120, 30));
        textFieldID.setMinimumSize(new java.awt.Dimension(120, 30));
        textFieldID.setPreferredSize(new java.awt.Dimension(120, 30));
        textFieldID.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldID, gridBagConstraints);

        labelNama.setText("Nama Produk");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelNama, gridBagConstraints);

        textFieldNama.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldNama.setMaximumSize(new java.awt.Dimension(200, 30));
        textFieldNama.setMinimumSize(new java.awt.Dimension(200, 30));
        textFieldNama.setPreferredSize(new java.awt.Dimension(200, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldNama, gridBagConstraints);

        labelAlamat.setText("Jenis Produk");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelAlamat, gridBagConstraints);

        textFieldJenisP.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldJenisP.setMaximumSize(new java.awt.Dimension(120, 30));
        textFieldJenisP.setMinimumSize(new java.awt.Dimension(120, 30));
        textFieldJenisP.setPreferredSize(new java.awt.Dimension(120, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldJenisP, gridBagConstraints);

        labelNoTelp.setText("Harga");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelNoTelp, gridBagConstraints);

        textFieldHarga.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldHarga.setMaximumSize(new java.awt.Dimension(120, 30));
        textFieldHarga.setMinimumSize(new java.awt.Dimension(120, 30));
        textFieldHarga.setPreferredSize(new java.awt.Dimension(120, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldHarga, gridBagConstraints);

        labelStock.setText("Stok");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelStock, gridBagConstraints);

        textFieldStock.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldStock.setMaximumSize(new java.awt.Dimension(120, 30));
        textFieldStock.setMinimumSize(new java.awt.Dimension(120, 30));
        textFieldStock.setPreferredSize(new java.awt.Dimension(120, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldStock, gridBagConstraints);

        btnTambah.setBackground(new java.awt.Color(153, 255, 153));
        btnTambah.setText("Tambah");
        btnTambah.setBorder(null);
        btnTambah.setMaximumSize(new java.awt.Dimension(75, 30));
        btnTambah.setMinimumSize(new java.awt.Dimension(75, 30));
        btnTambah.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(btnTambah, gridBagConstraints);

        btnBatal.setBackground(new java.awt.Color(255, 102, 102));
        btnBatal.setText("Batal");
        btnBatal.setBorder(null);
        btnBatal.setMaximumSize(new java.awt.Dimension(75, 30));
        btnBatal.setMinimumSize(new java.awt.Dimension(75, 30));
        btnBatal.setPreferredSize(new java.awt.Dimension(75, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(btnBatal, gridBagConstraints);

        containerDetail.add(body, java.awt.BorderLayout.CENTER);

        containerContent.add(containerDetail, java.awt.BorderLayout.NORTH);

        containerTable.setMaximumSize(new java.awt.Dimension(1720, 780));
        containerTable.setMinimumSize(new java.awt.Dimension(1720, 780));
        containerTable.setPreferredSize(new java.awt.Dimension(1720, 780));
        containerTable.setLayout(new java.awt.BorderLayout());

        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 0, 10), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0))));
        scrollPane.setMaximumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setMinimumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setPreferredSize(new java.awt.Dimension(1720, 980));

        tablePelanggan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Produk", "Nama Produk", "Jenis Produk", "Harga", "Stok"
            }
        ));
        tablePelanggan.setGridColor(new java.awt.Color(255, 255, 255));
        tablePelanggan.setMaximumSize(new java.awt.Dimension(1720, 900));
        tablePelanggan.setMinimumSize(new java.awt.Dimension(1720, 900));
        tablePelanggan.setPreferredSize(new java.awt.Dimension(1720, 900));
        tablePelanggan.setRowHeight(30);
        tablePelanggan.getTableHeader().setResizingAllowed(false);
        tablePelanggan.getTableHeader().setReorderingAllowed(false);
        scrollPane.setViewportView(tablePelanggan);
        tablePelanggan.getAccessibleContext().setAccessibleName("");
        tablePelanggan.getAccessibleContext().setAccessibleDescription("");

        containerTable.add(scrollPane, java.awt.BorderLayout.CENTER);

        containerContent.add(containerTable, java.awt.BorderLayout.CENTER);

        add(containerContent, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void searchBarFocusGained(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusGained

    }//GEN-LAST:event_searchBarFocusGained

    private void searchBarFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusLost

    }//GEN-LAST:event_searchBarFocusLost

    private void buttonSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSearchActionPerformed

    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased

    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed

    }//GEN-LAST:event_searchBarActionPerformed

    private void textFieldIDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_textFieldIDActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_textFieldIDActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel IdProduk;
    private javax.swing.JPanel body;
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton buttonSearch;
    private javax.swing.JPanel containerContent;
    private javax.swing.JPanel containerDetail;
    private javax.swing.JPanel containerDetailPanel;
    private javax.swing.JPanel containerSearch;
    private javax.swing.JPanel containerTable;
    private javax.swing.JPanel containerUltilites;
    private javax.swing.JLabel detailPanel;
    private javax.swing.JLabel labelAlamat;
    private javax.swing.JLabel labelNama;
    private javax.swing.JLabel labelNoTelp;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JLabel labelStock;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tablePelanggan;
    private javax.swing.JTextField textFieldHarga;
    private javax.swing.JTextField textFieldID;
    private javax.swing.JTextField textFieldJenisP;
    private javax.swing.JTextField textFieldNama;
    private javax.swing.JTextField textFieldStock;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
