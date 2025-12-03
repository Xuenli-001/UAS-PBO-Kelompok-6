package view;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import dao.PelangganDAO;
import dao.ProdukDAO;
import model.Pelanggan;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.List;

import dao.TransaksiDAO;
import dao.TransaksiProdukDAO;
import java.text.SimpleDateFormat;
import model.Produk;
import model.Transaksi;
import model.TransaksiProduk;


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author dedef
 */
public class FormHistoriProduk extends javax.swing.JPanel {

    private DefaultTableModel tableModel;
    private TransaksiProdukDAO transaksiProdukDAO;
    private TransaksiDAO transaksiDAO;
    private PelangganDAO pelangganDAO;
    private ProdukDAO produkDAO;
    private SimpleDateFormat dateFormat;

    public FormHistoriProduk() {
        initComponents();
        
        // Inisialisasi DAO
        transaksiProdukDAO = new TransaksiProdukDAO();
        transaksiDAO = new TransaksiDAO();
        pelangganDAO = new PelangganDAO();
        produkDAO = new ProdukDAO();
        dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        
        // Setup table
        setupTable();
        
        // Load data
        loadHistoriProduk();
    }

    private void setupTable() {
        tableModel = (DefaultTableModel) tablePelanggan.getModel();
        
        // Setup table appearance
        tablePelanggan.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        tablePelanggan.getTableHeader().setOpaque(false);
        tablePelanggan.getTableHeader().setBackground(new java.awt.Color(230, 230, 230));
        tablePelanggan.getTableHeader().setForeground(new java.awt.Color(50, 50, 50));
        tablePelanggan.setRowHeight(30);
        tablePelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths
        tablePelanggan.getColumnModel().getColumn(0).setPreferredWidth(100); // ID Transaksi
        tablePelanggan.getColumnModel().getColumn(1).setPreferredWidth(100); // ID TProduk
        tablePelanggan.getColumnModel().getColumn(3).setPreferredWidth(150); // Tanggal
        tablePelanggan.getColumnModel().getColumn(4).setPreferredWidth(200); // Nama Pelanggan
        tablePelanggan.getColumnModel().getColumn(2).setPreferredWidth(100); // ID Produk
        tablePelanggan.getColumnModel().getColumn(5).setPreferredWidth(200); // Nama Produk
        tablePelanggan.getColumnModel().getColumn(6).setPreferredWidth(80);  // Jumlah
        tablePelanggan.getColumnModel().getColumn(7).setPreferredWidth(120); // Subtotal
    }

    private void loadHistoriProduk() {
        try {
            tableModel.setRowCount(0);
            
            // Ambil semua transaksi
            List<Transaksi> daftarTransaksi = transaksiDAO.getAllTransaksi();
            
            int totalRows = 0;
            
            for (Transaksi transaksi : daftarTransaksi) {
                // Ambil data pelanggan
                Pelanggan pelanggan = pelangganDAO.getPelangganById(transaksi.getIdPelanggan());
                String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "N/A";
                
                // Ambil detail transaksi produk
                List<TransaksiProduk> daftarProduk = transaksiProdukDAO.getByIdTransaksi(transaksi.getIdTransaksi());
                
                for (TransaksiProduk tp : daftarProduk) {
                    // Ambil data produk
                    Produk produk = produkDAO.getProdukById(tp.getIdProduk());
                    String namaProduk = produk != null ? produk.getNamaProduk() : "N/A";
                    
                    // Format tanggal
                    String tanggal = dateFormat.format(transaksi.getTanggalTransaksi());
                    
                    // Format subtotal
                    String subtotalStr = String.format("Rp %,.2f", tp.getSubtotal());
                    
                    // Tambah ke table
                    tableModel.addRow(new Object[]{
                        transaksi.getIdTransaksi(),
                        tp.getIdTransaksiProduk(),
                        tp.getIdProduk(),
                        tanggal,
                        namaPelanggan,
                        namaProduk,
                        tp.getJumlah(),
                        subtotalStr
                    });
                    
                    totalRows++;
                }
            }
            
            // Update label
            labelShowData.setText("<html><b style='color:black;'>" + totalRows + " transaksi produk</b></html>");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading histori produk: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void searchTransaksi() {
        String keyword = searchBar.getText().trim();
        
        if (keyword.isEmpty() || keyword.equals("Search")) {
            loadHistoriProduk();
            return;
        }
        
        try {
            tableModel.setRowCount(0);
            keyword = keyword.toLowerCase();
            int count = 0;
            
            // Ambil semua transaksi
            List<Transaksi> daftarTransaksi = transaksiDAO.getAllTransaksi();
            
            for (Transaksi transaksi : daftarTransaksi) {
                // Ambil data pelanggan
                Pelanggan pelanggan = pelangganDAO.getPelangganById(transaksi.getIdPelanggan());
                String namaPelanggan = pelanggan != null ? pelanggan.getNamaPelanggan() : "N/A";
                
                // Ambil detail transaksi produk
                List<TransaksiProduk> daftarProduk = transaksiProdukDAO.getByIdTransaksi(transaksi.getIdTransaksi());
                
                for (TransaksiProduk tp : daftarProduk) {
                    // Ambil data produk
                    Produk produk = produkDAO.getProdukById(tp.getIdProduk());
                    String namaProduk = produk != null ? produk.getNamaProduk() : "N/A";
                    
                    // Filter berdasarkan keyword
                    if (transaksi.getIdTransaksi().toLowerCase().contains(keyword) ||
                        tp.getIdTransaksiProduk().toLowerCase().contains(keyword) ||
                        namaPelanggan.toLowerCase().contains(keyword) ||
                        tp.getIdProduk().toLowerCase().contains(keyword) ||
                        namaProduk.toLowerCase().contains(keyword)) {
                        
                        String tanggal = dateFormat.format(transaksi.getTanggalTransaksi());
                        String subtotalStr = String.format("Rp %,.2f", tp.getSubtotal());
                        
                        tableModel.addRow(new Object[]{
                            transaksi.getIdTransaksi(),
                            tp.getIdTransaksiProduk(),
                            tanggal,
                            namaPelanggan,
                            tp.getIdProduk(),
                            namaProduk,
                            tp.getJumlah(),
                            subtotalStr
                        });
                        
                        count++;
                    }
                }
            }
            
            labelShowData.setText("<html><b style='color:black;'>" + count + " transaksi ditemukan</b></html>");
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error searching: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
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
        detailPanel.setIcon(new FlatSVGIcon("resources/images/icon_Layanan.svg"));
        detailPanel.setText("HISTORI PRODUK");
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

        containerTable.setMaximumSize(new java.awt.Dimension(1720, 780));
        containerTable.setMinimumSize(new java.awt.Dimension(1720, 780));
        containerTable.setPreferredSize(new java.awt.Dimension(1720, 780));
        containerTable.setLayout(new java.awt.BorderLayout());

        scrollPane.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0))));
        scrollPane.setMaximumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setMinimumSize(new java.awt.Dimension(1720, 980));
        scrollPane.setPreferredSize(new java.awt.Dimension(1720, 980));

        tablePelanggan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID Transaksi", "ID TProduk", "ID Produk", "Tanggal Transaksi", "Nama Pelanggan", "Produk", "Jumlah", "Sub Total"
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
    if (searchBar.getText().equals("Search")) {
        searchBar.setText("");
    }
    }//GEN-LAST:event_searchBarFocusGained

    private void searchBarFocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_searchBarFocusLost
    if (searchBar.getText().trim().isEmpty()) {
        searchBar.setText("Search");
}

    }//GEN-LAST:event_searchBarFocusLost

    private void buttonSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonSearchActionPerformed
    searchTransaksi();
    }//GEN-LAST:event_buttonSearchActionPerformed

    private void searchBarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_searchBarKeyReleased
    searchTransaksi();
    }//GEN-LAST:event_searchBarKeyReleased

    private void searchBarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBarActionPerformed
    searchTransaksi();
    }//GEN-LAST:event_searchBarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton buttonSearch;
    private javax.swing.JPanel containerContent;
    private javax.swing.JPanel containerDetailPanel;
    private javax.swing.JPanel containerSearch;
    private javax.swing.JPanel containerTable;
    private javax.swing.JPanel containerUltilites;
    private javax.swing.JLabel detailPanel;
    private javax.swing.JLabel labelShowData;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField searchBar;
    private javax.swing.JTable tablePelanggan;
    private javax.swing.JPanel wrapperHeader;
    private javax.swing.JPanel wrapperSearch;
    // End of variables declaration//GEN-END:variables
}
