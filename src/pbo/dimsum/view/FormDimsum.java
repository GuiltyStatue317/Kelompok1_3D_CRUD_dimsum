package pbo.dimsum.view;

import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import pbo.dimsum.config.PenangananError;
import pbo.dimsum.dao.DimsumDAO;
import pbo.dimsum.dao.OperasiCRUD;
import pbo.dimsum.model.Dimsum;

public class FormDimsum extends JPanel {

    private final JTextField fieldId = new JTextField();
    private final JTextField fieldNama = new JTextField();
    private final JTextField fieldStok = new JTextField();
    private final JTextField fieldCari = new JTextField(18);
    private final JLabel labelJumlah = new JLabel("Jumlah data: 0");
    private final JButton tombolTambah = new JButton("Tambahkan");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama Dimsum", "Stok Matang (pcs)"}, 0);
    private final JTable tabel = new JTable(model);
    private final OperasiCRUD<Dimsum> dao = new DimsumDAO();

    public FormDimsum() {
        fieldId.setEditable(false);
        JButton tombolUbah = new JButton("Ubah");
        JButton tombolHapus = new JButton("Hapus");
        JButton tombolBersih = new JButton("Bersihkan");
        JButton tombolCari = new JButton("Cari");
        JButton tombolRefresh = new JButton("Refresh");

        UiLayout.buildMasterCrudLayout(this,
                new String[]{"ID Dimsum (Otomatis):", "Nama Dimsum:", "Stok Matang:"},
                new JComponent[]{fieldId, fieldNama, fieldStok},
                new JButton[]{tombolTambah, tombolUbah, tombolHapus, tombolBersih},
                "Cari nama dimsum:", fieldCari, tombolCari, tombolRefresh, labelJumlah, tabel);

        tombolTambah.addActionListener(e -> simpan());
        tombolUbah.addActionListener(e -> ubah());
        tombolHapus.addActionListener(e -> hapus());
        tombolBersih.addActionListener(e -> bersihkan());
        tombolCari.addActionListener(e -> cari());
        tombolRefresh.addActionListener(e -> refreshData());
        tabel.getSelectionModel().addListSelectionListener(this::pilihBaris);

        tampilkanSemua();
    }

    public void refreshData() {
        fieldCari.setText("");
        tampilkanSemua();
        bersihkan();
    }

    private void isiTabel(List<Dimsum> daftar) {
        model.setRowCount(0);
        for (Dimsum dimsum : daftar) {
            model.addRow(new Object[]{
                dimsum.getIdDimsum(), dimsum.getNamaDimsum(), dimsum.getStokMatang()
            });
        }
        labelJumlah.setText("Jumlah data: " + daftar.size());
    }

    private void tampilkanSemua() {
        try {
            isiTabel(dao.getAll());
        } catch (SQLException ex) {
            PenangananError.tampilKesalahan(this, "Data tidak dapat dimuat", "Periksa koneksi dan data.", ex);
        }
    }

    private void cari() {
        String kata = fieldCari.getText().trim();
        if (kata.isEmpty()) {
            tampilkanSemua();
            return;
        }
        try {
            isiTabel(dao.search(kata));
        } catch (SQLException ex) {
            PenangananError.tampilKesalahan(this, "Pencarian gagal", "Periksa koneksi dan data.", ex);
        }
    }

    private boolean inputTidakValid() {
        String nama = fieldNama.getText().trim();
        String stok = fieldStok.getText().trim();
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dimsum wajib diisi.");
            fieldNama.requestFocus();
            return true;
        }
        try {
            int nilaiStok = Integer.parseInt(stok);
            if (nilaiStok < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa angka minimal 0.");
            fieldStok.requestFocus();
            return true;
        }
        return false;
    }

    private Dimsum ambilDimsumDariForm() {
        int id = fieldId.getText().isEmpty() ? 0 : Integer.parseInt(fieldId.getText());
        return new Dimsum(
                id,
                fieldNama.getText().trim(),
                Integer.parseInt(fieldStok.getText().trim())
        );
    }

    private void simpan() {
        if (inputTidakValid()) {
            return;
        }
        String nama = fieldNama.getText().trim();
        try {
            if (dao.isNamaSudahAda(nama, 0)) {
                JOptionPane.showMessageDialog(this,
                        "Dimsum \"" + nama + "\" sudah terdaftar! Pilih data di tabel lalu klik Ubah untuk memperbarui stok.",
                        "Data Duplikat", JOptionPane.WARNING_MESSAGE);
                fieldNama.requestFocus();
                return;
            }
            if (dao.insert(ambilDimsumDariForm())) {
                JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan.");
                tampilkanSemua();
                bersihkan();
            }
        } catch (SQLException ex) {
            PenangananError.tampilKesalahan(this, "Data gagal ditambahkan", "Periksa koneksi dan data.", ex);
        }
    }

    private void pilihBaris(ListSelectionEvent event) {
        if (event.getValueIsAdjusting()) {
            return;
        }
        int baris = tabel.getSelectedRow();
        if (baris >= 0) {
            fieldId.setText(model.getValueAt(baris, 0).toString());
            fieldNama.setText(model.getValueAt(baris, 1).toString());
            fieldStok.setText(model.getValueAt(baris, 2).toString());
            tombolTambah.setEnabled(false);
        }
    }

    private void ubah() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diubah.");
            return;
        }
        if (inputTidakValid()) {
            return;
        }
        try {
            Dimsum data = ambilDimsumDariForm();
            if (dao.isNamaSudahAda(data.getNamaDimsum(), data.getIdDimsum())) {
                JOptionPane.showMessageDialog(this,
                        "Nama dimsum \"" + data.getNamaDimsum() + "\" sudah digunakan oleh data lain.",
                        "Data Duplikat", JOptionPane.WARNING_MESSAGE);
                fieldNama.requestFocus();
                return;
            }
            if (dao.update(data)) {
                JOptionPane.showMessageDialog(this, "Data berhasil diubah.");
                tampilkanSemua();
                bersihkan();
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak ditemukan.");
            }
        } catch (SQLException ex) {
            PenangananError.tampilKesalahan(this, "Data gagal diubah", "Periksa koneksi dan data.", ex);
        }
    }

    private void hapus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus.");
            return;
        }
        int id = Integer.parseInt(model.getValueAt(baris, 0).toString());
        String nama = model.getValueAt(baris, 1).toString();
        int jawaban = JOptionPane.showConfirmDialog(this,
                "Hapus dimsum " + nama + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (jawaban != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus.");
                tampilkanSemua();
                bersihkan();
            }
        } catch (SQLException ex) {
            PenangananError.tampilKesalahan(this, "Data gagal dihapus", "Periksa koneksi dan data.", ex);
        }
    }

    private void bersihkan() {
        fieldId.setText("");
        fieldNama.setText("");
        fieldStok.setText("");
        tabel.clearSelection();
        tombolTambah.setEnabled(true);
        fieldNama.requestFocus();
    }
}
