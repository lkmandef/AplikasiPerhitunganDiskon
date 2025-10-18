/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author loona
 */

import java.awt.Color;
import java.awt.event.ItemEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Hashtable;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class FormDiskon extends javax.swing.JFrame {

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private boolean syncing = false;

    // Tombol ekstra (dibuat manual, tidak dari GUI Builder)
    private javax.swing.JButton btnSimpanRiwayat;
    private javax.swing.JButton btnHapusRiwayat;

    public FormDiskon() {
        initComponents();

        // ==== Inisialisasi tambahan ====
        setTitle("Aplikasi Perhitungan Diskon");
        setLocationRelativeTo(null);
        setResizable(false);
        getRootPane().setDefaultButton(btnHitung); // Enter => Hitung

        // Rata kanan untuk angka & hasil tidak bisa diedit
        txtHargaAsli.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtHargaAkhir.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtHemat.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtHargaAkhir.setEditable(false);
        txtHemat.setEditable(false);

        // Label terkait (aksesibilitas) & mnemonic
        jLabel1.setLabelFor(txtHargaAsli);
        jLabel2.setLabelFor(cmbDiskon);
        jLabel3.setLabelFor(txtKupon);
        jLabel4.setLabelFor(txtHargaAkhir);
        jLabel5.setLabelFor(txtHemat);
        btnHitung.setMnemonic('H');
        btnReset.setMnemonic('R');

        // ===== Combo: hanya 5,10,15,20,25,30 =====
        javax.swing.DefaultComboBoxModel<String> model = new javax.swing.DefaultComboBoxModel<>();
        for (int v : new int[]{5, 10, 15, 20, 25, 30}) model.addElement(v + "%");
        cmbDiskon.setModel(model);

        // Combo editable agar bisa menampilkan "27%" (read-only untuk user)
        cmbDiskon.setEditable(true);
        java.awt.Component ed = cmbDiskon.getEditor().getEditorComponent();
        if (ed instanceof javax.swing.JTextField) {
            ((javax.swing.JTextField) ed).setEditable(false);
        }
        cmbDiskon.setSelectedItem("10%");

        // ===== Slider: 1..30, snap 1, label 1,5,10,...30 =====
        sliderDiskon.setMinimum(1);
        sliderDiskon.setMaximum(30);
        sliderDiskon.setMajorTickSpacing(5);
        sliderDiskon.setMinorTickSpacing(1);
        sliderDiskon.setPaintTicks(true);
        sliderDiskon.setSnapToTicks(true);

        Hashtable<Integer, javax.swing.JComponent> labels = new Hashtable<>();
        labels.put(1,  new javax.swing.JLabel("1"));
        labels.put(5,  new javax.swing.JLabel("5"));
        labels.put(10, new javax.swing.JLabel("10"));
        labels.put(15, new javax.swing.JLabel("15"));
        labels.put(20, new javax.swing.JLabel("20"));
        labels.put(25, new javax.swing.JLabel("25"));
        labels.put(30, new javax.swing.JLabel("30"));
        sliderDiskon.setLabelTable(labels);
        sliderDiskon.setPaintLabels(true);
        sliderDiskon.setValue(10);

        // ===== Sinkronisasi =====
        // Combo -> Slider
        cmbDiskon.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                if (syncing) return;
                syncing = true;
                String s = e.getItem().toString().replace("%", "").trim();
                try {
                    int v = Integer.parseInt(s);
                    if (v >= 1 && v <= 30) sliderDiskon.setValue(v);
                } catch (NumberFormatException ignored) {}
                syncing = false;
            }
        });
        // Slider -> Combo (boleh tampil "27%")
        sliderDiskon.addChangeListener(evt -> {
            if (syncing) return;
            syncing = true;
            int v = sliderDiskon.getValue();
            cmbDiskon.setSelectedItem(v + "%");
            syncing = false;
        });

        // ===== Tooltip =====
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Input & Hasil"));
        jScrollPane2.setBorder(javax.swing.BorderFactory.createTitledBorder("Riwayat Perhitungan"));
        txtHargaAsli.setToolTipText("Masukkan harga, contoh: 100000 atau 100.000");
        cmbDiskon.setToolTipText("Pilih 5/10/15/20/25/30% atau geser slider 1–30");
        txtKupon.setToolTipText("Kode kupon: SAVE10 (10%), HEMAT5 (5%), atau DISC7 (7%)");

        // ===== Panel bawah: tombol + riwayat (BorderLayout) =====
        jPanel2.removeAll();
        jPanel2.setLayout(new java.awt.BorderLayout(10, 8));

        javax.swing.JPanel toolbar = new javax.swing.JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 2));

        // Buat tombol tambahan
        btnSimpanRiwayat = new javax.swing.JButton("Simpan Riwayat…");
        btnHapusRiwayat  = new javax.swing.JButton("Hapus Riwayat");
        toolbar.add(btnHitung);
        toolbar.add(btnReset);
        toolbar.add(btnSimpanRiwayat);
        toolbar.add(btnHapusRiwayat);
        jPanel2.add(toolbar, java.awt.BorderLayout.NORTH);

        areaRiwayat.setLineWrap(true);
        areaRiwayat.setWrapStyleWord(true);
        areaRiwayat.setRows(7);
        jScrollPane2.setPreferredSize(new java.awt.Dimension(400, 140));
        jPanel2.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        jPanel2.revalidate();
        jPanel2.repaint();

        // ===== Actions =====
        btnHitung.addActionListener(e -> hitung());
        btnReset.addActionListener(e -> resetForm());
        btnSimpanRiwayat.addActionListener(e -> simpanRiwayat());
        btnHapusRiwayat.addActionListener(e -> areaRiwayat.setText(""));
        txtHargaAsli.addActionListener(e -> hitung()); // Enter di field
        txtKupon.addActionListener(e -> hitung());

        // Pastikan ukuran frame pas setelah ubah layout
        javax.swing.SwingUtilities.invokeLater(this::pack);
    }

    // ===================== LOGIKA APLIKASI =====================
    private void hitung() {
        try {
            clearError(txtHargaAsli);

            String hargaStr = txtHargaAsli.getText().trim();
            if (hargaStr.isEmpty()) throw new NumberFormatException("Harga kosong");

            // Terima input dengan titik/koma pemisah
            double hargaAsli = parseHarga(hargaStr);
            if (hargaAsli < 0) throw new NumberFormatException("Harga negatif");

            int diskonPersen = sliderDiskon.getValue();
            double diskonKupon = getDiskonKupon(txtKupon.getText().trim());

            double totalDiskon = diskonPersen + diskonKupon;
            totalDiskon = Math.max(0, Math.min(100, totalDiskon));

            double hemat = hargaAsli * totalDiskon / 100.0;
            double hargaAkhir = hargaAsli - hemat;

            txtHargaAkhir.setText(rupiah.format(hargaAkhir));
            txtHemat.setText(rupiah.format(hemat));

            String comboText = String.valueOf(cmbDiskon.getSelectedItem()).replace("%", "").trim();
            areaRiwayat.append(String.format(
                    "Harga: %s | Diskon: %.1f%% (combo %s%% / slider %d%% + kupon %.1f%%) | Akhir: %s | Hemat: %s%n",
                    rupiah.format(hargaAsli), totalDiskon, comboText, sliderDiskon.getValue(),
                    diskonKupon, rupiah.format(hargaAkhir), rupiah.format(hemat)
            ));

        } catch (NumberFormatException ex) {
            setError(txtHargaAsli);
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan angka yang valid untuk Harga Asli.\nDetail: " + ex.getMessage(),
                    "Input tidak valid",
                    JOptionPane.ERROR_MESSAGE
            );
            txtHargaAsli.requestFocus();
        }
    }

    private void resetForm() {
        clearError(txtHargaAsli);
        txtHargaAsli.setText("");
        txtHargaAkhir.setText("");
        txtHemat.setText("");
        txtKupon.setText("");
        cmbDiskon.setSelectedItem("10%");
        sliderDiskon.setValue(10);
        areaRiwayat.setText("");
        txtHargaAsli.requestFocus();
    }

    private void simpanRiwayat() {
        if (areaRiwayat.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Riwayat masih kosong.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Riwayat Perhitungan");
        chooser.setSelectedFile(new File("riwayat-diskon.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(chooser.getSelectedFile())) {
                fw.write(areaRiwayat.getText());
                JOptionPane.showMessageDialog(this, "Riwayat tersimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Kupon: SAVE10 (10%), HEMAT5 (5%), atau DISCn (n%)
// Kupon: SAVE10 (10%), HEMAT5 (5%), atau DISCn (n%)
private double getDiskonKupon(String kode) {
    if (kode == null) return 0.0;
    kode = kode.trim();
    if (kode.isEmpty()) return 0.0;

    if (kode.equalsIgnoreCase("SAVE10")) return 10.0;
    if (kode.equalsIgnoreCase("HEMAT5")) return 5.0;

    String up = kode.toUpperCase(java.util.Locale.ROOT);
    if (up.startsWith("DISC")) {
        String n = up.substring(4).replaceAll("[^0-9]", "");
        if (!n.isEmpty()) {
            try { return Double.parseDouble(n); }
            catch (NumberFormatException ignored) {}
        }
    }
    return 0.0;
}


    // Terima "100000", "100.000", "100,000"
    private double parseHarga(String s) {
        String onlyDigits = s.replaceAll("[^0-9]", "");
        if (onlyDigits.isEmpty()) throw new NumberFormatException("Tidak ada angka");
        return Double.parseDouble(onlyDigits);
    }

    private void setError(javax.swing.JTextField tf) {
        tf.setBackground(new Color(255, 235, 238)); // merah muda
    }

    private void clearError(javax.swing.JTextField tf) {
        tf.setBackground(Color.WHITE);
    }
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        cmbDiskon = new javax.swing.JComboBox<>();
        sliderDiskon = new javax.swing.JSlider();
        txtKupon = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtHargaAsli = new javax.swing.JTextField();
        txtHargaAkhir = new javax.swing.JTextField();
        txtHemat = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        areaRiwayat = new javax.swing.JTextArea();
        btnReset = new javax.swing.JButton();
        btnHitung = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        cmbDiskon.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "10%", "20%", "30%" }));
        cmbDiskon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDiskonActionPerformed(evt);
            }
        });

        sliderDiskon.setPaintLabels(true);

        txtKupon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtKuponActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel1.setText("Harga Asli");

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel2.setText("Persentase Diskon");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel3.setText("Kode Kupon");

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel4.setText("Harga Akhir");

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 11)); // NOI18N
        jLabel5.setText("Penghematan");

        txtHargaAsli.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtHargaAsliActionPerformed(evt);
            }
        });

        txtHargaAkhir.setEditable(false);

        txtHemat.setEditable(false);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel5)
                    .addComponent(jLabel4))
                .addGap(119, 119, 119)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtHargaAsli)
                    .addComponent(cmbDiskon, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(sliderDiskon, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(txtKupon)
                    .addComponent(txtHargaAkhir)
                    .addComponent(txtHemat, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtHargaAsli, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(cmbDiskon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sliderDiskon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtKupon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtHargaAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtHemat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );

        areaRiwayat.setEditable(false);
        areaRiwayat.setColumns(20);
        areaRiwayat.setRows(5);
        jScrollPane1.setViewportView(areaRiwayat);

        jScrollPane2.setViewportView(jScrollPane1);

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        btnHitung.setText("Hitung");
        btnHitung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHitungActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnHitung)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnReset)
                .addGap(38, 38, 38)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(63, 63, 63))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnReset)
                    .addComponent(btnHitung))
                .addGap(147, 147, 147))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel6.setText("Aplikasi Perhitungan Diskon");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 374, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(88, 88, 88)
                        .addComponent(jLabel6)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnHitungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHitungActionPerformed
hitung();        // TODO add your handling code here:
    }//GEN-LAST:event_btnHitungActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
areaRiwayat.setText("");        // TODO add your handling code here:
    }//GEN-LAST:event_btnResetActionPerformed

    private void txtHargaAsliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHargaAsliActionPerformed
        hitung();        // TODO add your handling code here:
    }//GEN-LAST:event_txtHargaAsliActionPerformed

    private void txtKuponActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKuponActionPerformed
        hitung();        // TODO add your handling code here:
    }//GEN-LAST:event_txtKuponActionPerformed

    private void cmbDiskonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDiskonActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbDiskonActionPerformed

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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FormDiskon.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FormDiskon.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FormDiskon.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FormDiskon.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FormDiskon().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea areaRiwayat;
    private javax.swing.JButton btnHitung;
    private javax.swing.JButton btnReset;
    private javax.swing.JComboBox<String> cmbDiskon;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSlider sliderDiskon;
    private javax.swing.JTextField txtHargaAkhir;
    private javax.swing.JTextField txtHargaAsli;
    private javax.swing.JTextField txtHemat;
    private javax.swing.JTextField txtKupon;
    // End of variables declaration//GEN-END:variables
}
