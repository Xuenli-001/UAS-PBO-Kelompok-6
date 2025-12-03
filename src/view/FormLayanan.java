package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.LayananDAO;
import model.Layanan;
import util.IDGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */

public class FormLayanan extends javax.swing.JPanel {

    private LayananDAO layananDAO;
    private DefaultTableModel tableModel;
    private boolean isEditMode = false;

    public FormLayanan() {
        initComponents();
        btnBatal.putClientProperty("JButton.disabledText", Color.BLACK);

        layananDAO = new LayananDAO();
        setupTable();
        setupButtonActions();
        setupSearchListener();
        loadLayananData();
        btnBatal.setEnabled(false);
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) tableLayanan.getModel();
        tableLayanan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        tableLayanan.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
                tableLayanan.getTableHeader().setOpaque(false);
        tableLayanan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tableLayanan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tableLayanan.setRowHeight(30);
        tableLayanan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tableLayanan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tableLayanan.getSelectedRow();
                if (row >= 0) {
                    loadFormData(row);
                }
            }
        });

        if (tableModel.getColumnCount() == 4) {
            tableModel.addColumn("Action");
        }
    }

    private void setupButtonActions() {
        btnTambah.addActionListener(evt -> {
            if (isEditMode) {
                updateLayanan();
            } else {
                tambahLayanan();
            }
        });

        btnBatal.addActionListener(evt -> clearForm());

        tableLayanan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tableLayanan.rowAtPoint(evt.getPoint());
                int col = tableLayanan.columnAtPoint(evt.getPoint());

                if (row >= 0 && col == 4) {
                    deleteLayanan(row);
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

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (searchBar.getText().isEmpty()) {
                    searchBar.setText("Search");
                    searchBar.setForeground(Color.GRAY);
                }
            }
        });

        searchBar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchLayanan();
            }
        });

        buttonSearch.addActionListener(evt -> searchLayanan());
    }

    private void loadLayananData() {
        try {
            tableModel.setRowCount(0);
            List<Layanan> daftar = layananDAO.getAllLayanan();
            for (Layanan l : daftar) {
                tableModel.addRow(new Object[]{
                    l.getIdLayanan(),
                    l.getJenisLayanan(),
                    l.getKeterangan(),
                    "Rp " + String.format("%,.0f", l.getBiaya()),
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
        textFieldAlamat.setText((String) tableModel.getValueAt(row, 2));
        
        String biayaStr = tableModel.getValueAt(row, 3).toString()
                .replace("Rp ", "")
                .replace(",", "")
                .replace(".", "");
        textFieldNoTelp.setText(biayaStr);

        textFieldID.setEditable(false);
        btnTambah.setText("Update");
        btnBatal.setEnabled(true);
        isEditMode = true;
    }

    private void clearForm() {
        textFieldID.setText("");
        textFieldNama.setText("");
        textFieldAlamat.setText("");
        textFieldNoTelp.setText("");
        textFieldID.setEditable(true);
        btnTambah.setText("Tambah");
        btnBatal.setEnabled(false);
        isEditMode = false;
        tableLayanan.clearSelection();
        labelShowData.setText("");
    }

    private void tambahLayanan() {
        String id = textFieldID.getText().trim();
        String jenis = textFieldNama.getText().trim();
        String keterangan = textFieldAlamat.getText().trim();
        String biayaStr = textFieldNoTelp.getText().trim();

        if (id.isEmpty() || jenis.isEmpty() || keterangan.isEmpty() || biayaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal biaya;
        try {
            biaya = new BigDecimal(biayaStr);
            if (biaya.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Biaya harus lebih dari 0!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Biaya harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (layananDAO.getLayananById(id) != null) {
            JOptionPane.showMessageDialog(this, "ID Layanan sudah ada! Gunakan ID lain.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Layanan l = new Layanan(id, jenis, keterangan, biaya);

        if (layananDAO.tambahLayanan(l)) {
            JOptionPane.showMessageDialog(this, "✓ Layanan berhasil ditambahkan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadLayananData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan layanan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateLayanan() {
        String id = textFieldID.getText().trim();
        String jenis = textFieldNama.getText().trim();
        String keterangan = textFieldAlamat.getText().trim();
        String biayaStr = textFieldNoTelp.getText().trim();

        if (id.isEmpty() || jenis.isEmpty() || keterangan.isEmpty() || biayaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BigDecimal biaya;
        try {
            biaya = new BigDecimal(biayaStr);
            if (biaya.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Biaya harus lebih dari 0!",
                        "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Biaya harus berupa angka!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Layanan l = new Layanan(id, jenis, keterangan, biaya);

        if (layananDAO.updateLayanan(l)) {
            JOptionPane.showMessageDialog(this, "✓ Layanan berhasil diupdate!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadLayananData();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengupdate layanan!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteLayanan(int row) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus layanan ini?\nPeringatan: Data transaksi terkait juga akan terpengaruh!",
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String id = (String) tableModel.getValueAt(row, 0);

            if (layananDAO.deleteLayanan(id)) {
                JOptionPane.showMessageDialog(this, "✓ Layanan berhasil dihapus!",
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadLayananData();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus layanan!\nMungkin ada data transaksi yang terkait.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchLayanan() {
        String keyword = searchBar.getText().trim();

        if (keyword.isEmpty() || keyword.equals("Search")) {
            loadLayananData();
            labelShowData.setText("");
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<Layanan> daftar = layananDAO.getAllLayanan();
            keyword = keyword.toLowerCase();
            int count = 0;

            for (Layanan l : daftar) {
                if (l.getJenisLayanan().toLowerCase().contains(keyword)
                        || l.getIdLayanan().toLowerCase().contains(keyword)
                        || l.getKeterangan().toLowerCase().contains(keyword)) {
                    tableModel.addRow(new Object[]{
                        l.getIdLayanan(),
                        l.getJenisLayanan(),
                        l.getKeterangan(),
                        "Rp " + String.format("%,.0f", l.getBiaya()),
                        "Delete"
                    });
                    count++;
                }
            }

            labelShowData.setText("<html><b style='color:black;'>" + count + " layanan ditemukan</b></html>");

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
        IdPelanggan = new javax.swing.JLabel();
        textFieldID = new javax.swing.JTextField();
        labelNama = new javax.swing.JLabel();
        textFieldNama = new javax.swing.JTextField();
        labelAlamat = new javax.swing.JLabel();
        textFieldAlamat = new javax.swing.JTextField();
        labelNoTelp = new javax.swing.JLabel();
        textFieldNoTelp = new javax.swing.JTextField();
        btnTambah = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        containerTable = new javax.swing.JPanel();
        scrollPane = new javax.swing.JScrollPane();
        tableLayanan = new javax.swing.JTable();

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
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_person.svg"));
        detailPanel.setText("LAYANAN");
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

        IdPelanggan.setText("ID Layanan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(IdPelanggan, gridBagConstraints);

        textFieldID.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldID.setMaximumSize(new java.awt.Dimension(100, 30));
        textFieldID.setMinimumSize(new java.awt.Dimension(100, 30));
        textFieldID.setPreferredSize(new java.awt.Dimension(100, 30));
        textFieldID.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                textFieldIDActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldID, gridBagConstraints);

        labelNama.setText("Jenis Layanan");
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

        labelAlamat.setText("Keterangan");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelAlamat, gridBagConstraints);

        textFieldAlamat.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldAlamat.setMaximumSize(new java.awt.Dimension(300, 30));
        textFieldAlamat.setMinimumSize(new java.awt.Dimension(300, 30));
        textFieldAlamat.setPreferredSize(new java.awt.Dimension(300, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldAlamat, gridBagConstraints);

        labelNoTelp.setText("Biaya");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 50, 10, 10);
        body.add(labelNoTelp, gridBagConstraints);

        textFieldNoTelp.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)), javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1)));
        textFieldNoTelp.setMaximumSize(new java.awt.Dimension(200, 30));
        textFieldNoTelp.setMinimumSize(new java.awt.Dimension(200, 30));
        textFieldNoTelp.setPreferredSize(new java.awt.Dimension(200, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.insets = new java.awt.Insets(10, 10, 10, 10);
        body.add(textFieldNoTelp, gridBagConstraints);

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

        tableLayanan.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tableLayanan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Layanan", "Jenis Layanan", "Keterangan", "Biaya"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                true, true, false, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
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
    private javax.swing.JLabel IdPelanggan;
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
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tableLayanan;
    private javax.swing.JTextField textFieldAlamat;
    private javax.swing.JTextField textFieldID;
    private javax.swing.JTextField textFieldNama;
    private javax.swing.JTextField textFieldNoTelp;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
