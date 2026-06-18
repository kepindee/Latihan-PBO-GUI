import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JSeparator;
import javax.swing.table.DefaultTableModel;

public class FormNilaiMhs extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(FormNilaiMhs.class.getName());
    private static final String[] KOLOM_TABEL = {
            "No", "Nim", "Nama", "Nilai Uts", "Nilai Uas", "Nilai Tugas",
            "Nilai Akhir", "Nilai Huruf", "Predikat"
    };

    private final Connection con;
    private List<Mhs> cacheMhs = new ArrayList<>();
    private DefaultTableModel modelTabel;

    private JTextField nim, nama, nUTS, nUAS, nTugas;
    private JTextField nUTS1, nUAS1, nTugas1, nUTS2, nUAS2, nTugas2;
    private JButton proses, simpan, tambahLain, keluar, proses1, update, hapus;
    private JTable tabel;

    public FormNilaiMhs() {
        con = new DBConnection().getConnection();

        initComponents();
        setStatusAwal();
        if (con != null) {
            tampilkanDiTabel();
        }

        setTitle("Form Nilai Mahasiswa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void setStatusAwal() {
        nUTS1.setEditable(false);
        nUAS1.setEditable(false);
        nTugas1.setEditable(false);
        nUTS2.setEditable(false);
        nUAS2.setEditable(false);
        nTugas2.setEditable(false);
        simpan.setEnabled(false);
        update.setEnabled(false);
        hapus.setEnabled(false);
        proses1.setEnabled(false);
    }

    // ---------------------------------------------------------------
    // Pembangunan GUI
    // ---------------------------------------------------------------

    private static final java.awt.Color TEAL = new java.awt.Color(0, 188, 188);

    private void initComponents() {
        buatKomponen();
        setLayout(new BorderLayout(0, 0));

        JPanel containerPanel = new JPanel(new BorderLayout(0, 0));
        containerPanel.setBackground(TEAL);

        // Title label at top
        JLabel titleLabel = new JLabel("Form Nilai Mahasiswa", JLabel.CENTER);
        titleLabel.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 14));
        titleLabel.setForeground(java.awt.Color.BLACK);
        titleLabel.setPreferredSize(new java.awt.Dimension(0, 35));
        titleLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, java.awt.Color.BLACK));
        containerPanel.add(titleLabel, BorderLayout.NORTH);

        // Upper form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(TEAL);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        // Row 1: NIM, Nama
        // Label NIM
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        formPanel.add(createLabel("NIM"), gbc);
        // Field NIM
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(nim, gbc);

        // Label Nama
        gbc.gridx = 2;
        gbc.gridy = 0;
        formPanel.add(createLabel("Nama"), gbc);
        // Field Nama
        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nama, gbc);

        // Reset gridwidth & fill
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        // Row 2: Nilai UTS, Nilai UAS, Nilai Tugas
        // Label Nilai UTS
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(createLabel("Nilai UTS"), gbc);
        // Field Nilai UTS
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(nUTS, gbc);

        // Label Nilai UAS
        gbc.gridx = 2;
        gbc.gridy = 1;
        formPanel.add(createLabel("Nilai UAS"), gbc);
        // Field Nilai UAS
        gbc.gridx = 3;
        gbc.gridy = 1;
        formPanel.add(nUAS, gbc);

        // Label Nilai Tugas
        gbc.gridx = 4;
        gbc.gridy = 1;
        formPanel.add(createLabel("Nilai Tugas"), gbc);
        // Field Nilai Tugas
        gbc.gridx = 5;
        gbc.gridy = 1;
        formPanel.add(nTugas, gbc);

        // Row 3: Button Row 1 (Proses, Simpan, Tambah Lain)
        JPanel btnPanel1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        btnPanel1.setOpaque(false);
        btnPanel1.add(proses);
        btnPanel1.add(simpan);
        btnPanel1.add(tambahLain);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(btnPanel1, gbc);

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        // Row 4: Separator & Keluar
        JPanel sepPanel = new JPanel(new GridBagLayout());
        sepPanel.setOpaque(false);
        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.fill = GridBagConstraints.HORIZONTAL;
        sgbc.weightx = 1.0;
        sgbc.gridx = 0;
        sgbc.gridy = 0;
        sgbc.insets = new Insets(0, 0, 0, 20);

        JSeparator separator = new JSeparator(JSeparator.HORIZONTAL);
        separator.setForeground(java.awt.Color.BLACK);
        sepPanel.add(separator, sgbc);

        sgbc.fill = GridBagConstraints.NONE;
        sgbc.weightx = 0.0;
        sgbc.gridx = 1;
        sgbc.insets = new Insets(0, 0, 0, 0);
        sepPanel.add(keluar, sgbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(sepPanel, gbc);

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        // Row 5: Button Row 2 (Proses [proses1], Update, Hapus)
        JPanel btnPanel2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        btnPanel2.setOpaque(false);
        btnPanel2.add(proses1);
        btnPanel2.add(update);
        btnPanel2.add(hapus);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(btnPanel2, gbc);

        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;

        // Row 6: Outputs Row 1 (UTS 35%, UAS 35%, Tugas 30%)
        // Label UTS 35%
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(createLabel("UTS 35%"), gbc);
        // Field nUTS1
        gbc.gridx = 1;
        gbc.gridy = 5;
        formPanel.add(nUTS1, gbc);

        // Label UAS 35%
        gbc.gridx = 2;
        gbc.gridy = 5;
        formPanel.add(createLabel("UAS 35%"), gbc);
        // Field nUAS1
        gbc.gridx = 3;
        gbc.gridy = 5;
        formPanel.add(nUAS1, gbc);

        // Label Tugas 30%
        gbc.gridx = 4;
        gbc.gridy = 5;
        formPanel.add(createLabel("Tugas 30%"), gbc);
        // Field nTugas1
        gbc.gridx = 5;
        gbc.gridy = 5;
        formPanel.add(nTugas1, gbc);

        // Row 7: Outputs Row 2 (Nilai Akhir, Predikat, Nilai Huruf)
        // Label Nilai Akhir
        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(createLabel("Nilai Akhir"), gbc);
        // Field nUTS2
        gbc.gridx = 1;
        gbc.gridy = 6;
        formPanel.add(nUTS2, gbc);

        // Label Predikat
        gbc.gridx = 2;
        gbc.gridy = 6;
        formPanel.add(createLabel("Predikat"), gbc);
        // Field nTugas2
        gbc.gridx = 3;
        gbc.gridy = 6;
        formPanel.add(nTugas2, gbc);

        // Label Nilai Huruf
        gbc.gridx = 4;
        gbc.gridy = 6;
        formPanel.add(createLabel("Nilai Huruf"), gbc);
        // Field nUAS2
        gbc.gridx = 5;
        gbc.gridy = 6;
        formPanel.add(nUAS2, gbc);

        containerPanel.add(formPanel, BorderLayout.CENTER);

        // Scroll pane for JTable
        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(containerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        pasangAksi();
        pack();
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(java.awt.Color.BLACK);
        return label;
    }

    private void buatKomponen() {
        nim = new JTextField(10);
        nama = new JTextField(15);
        nUTS = new JTextField(8);
        nUAS = new JTextField(8);
        nTugas = new JTextField(8);
        nUTS1 = new JTextField(8);
        nUAS1 = new JTextField(8);
        nTugas1 = new JTextField(8);
        nUTS2 = new JTextField(8);
        nUAS2 = new JTextField(8);
        nTugas2 = new JTextField(10);

        proses = new JButton("Proses");
        simpan = new JButton("Simpan");
        tambahLain = new JButton("Tambah Lain");
        proses1 = new JButton("Proses");
        update = new JButton("Update");
        hapus = new JButton("Hapus");
        keluar = new JButton("Keluar");

        modelTabel = new DefaultTableModel(KOLOM_TABEL, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(modelTabel);
    }

    private void pasangAksi() {
        proses.addActionListener(e -> prosesHitungNilai());
        simpan.addActionListener(e -> simpanData());
        tambahLain.addActionListener(e -> kosongkanUntukInputBaru());
        proses1.addActionListener(e -> {
            prosesHitungNilai();
            update.setEnabled(true);
        });
        update.addActionListener(e -> updateData());
        hapus.addActionListener(e -> hapusData());
        keluar.addActionListener(e -> dispose());

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int index = tabel.getSelectedRow();
            if (index < 0) {
                return;
            }
            terpilih(index);
            proses1.setEnabled(true);
            hapus.setEnabled(true);
        });
    }

    private void prosesHitungNilai() {
        try {
            String ni = nim.getText().trim();
            String na = nama.getText().trim();
            double ts = Double.parseDouble(nUTS.getText().trim());
            double as = Double.parseDouble(nUAS.getText().trim());
            double tgs = Double.parseDouble(nTugas.getText().trim());

            Mhs m = new Mhs(ni, na, ts, as, tgs);
            nUTS1.setText(String.valueOf(m.uts()));
            nUAS1.setText(String.valueOf(m.uas()));
            nTugas1.setText(String.valueOf(m.tugas()));
            nUTS2.setText(String.valueOf(m.nilaiAkhir()));
            nUAS2.setText(m.getNilaiHuruf());
            nTugas2.setText(m.getPredikat());

            simpan.setEnabled(true);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Inputan Anda Kosong atau Tidak Valid",
                    "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private List<Mhs> ambilDataMahasiswa() {
        List<Mhs> daftar = new ArrayList<>();
        if (con == null) {
            return daftar;
        }
        String query = "SELECT nim, nama, nilai_uts, nilai_uas, nilai_tugas, nilai_akhir, nilai_huruf, predikat FROM mhs";

        try (PreparedStatement ps = con.prepareStatement(query);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Mhs(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getDouble("nilai_uts"),
                        rs.getDouble("nilai_uas"),
                        rs.getDouble("nilai_tugas"),
                        rs.getDouble("nilai_akhir"),
                        rs.getString("nilai_huruf"),
                        rs.getString("predikat")));
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Gagal mengambil data mahasiswa", ex);
        }
        return daftar;
    }

    private void tampilkanDiTabel() {
        cacheMhs = ambilDataMahasiswa();
        modelTabel.setRowCount(0);

        int no = 1;
        for (Mhs m : cacheMhs) {
            modelTabel.addRow(new Object[] {
                    no++, m.getNim(), m.getNama(), m.uts(), m.uas(), m.tugas(),
                    m.nilaiAkhir(), m.getNilaiHuruf(), m.getPredikat()
            });
        }
    }

    private void terpilih(int index) {
        if (index < 0 || index >= cacheMhs.size()) {
            return;
        }
        Mhs m = cacheMhs.get(index);
        nim.setText(m.getNim());
        nama.setText(m.getNama());
        nUTS.setText(String.valueOf(m.uts()));
        nUAS.setText(String.valueOf(m.uas()));
        nTugas.setText(String.valueOf(m.tugas()));
    }

    private void kosongkanTextField() {
        JTextField[] semuaField = { nim, nama, nUTS, nUAS, nTugas, nUTS1, nUAS1, nTugas1, nUTS2, nUAS2, nTugas2 };
        for (JTextField f : semuaField) {
            f.setText("");
        }
    }

    private void kosongkanUntukInputBaru() {
        kosongkanTextField();
        simpan.setEnabled(false);
    }

    private void isiParameterNilai(PreparedStatement ps, int mulai) throws SQLException {
        ps.setString(mulai, nim.getText().trim());
        ps.setString(mulai + 1, nama.getText().trim());
        ps.setDouble(mulai + 2, Double.parseDouble(nUTS.getText().trim()));
        ps.setDouble(mulai + 3, Double.parseDouble(nUAS.getText().trim()));
        ps.setDouble(mulai + 4, Double.parseDouble(nTugas.getText().trim()));
        ps.setDouble(mulai + 5, Double.parseDouble(nUTS2.getText().trim()));
        ps.setString(mulai + 6, nUAS2.getText().trim());
        ps.setString(mulai + 7, nTugas2.getText().trim());
    }

    private void simpanData() {
        String query = "INSERT INTO mhs(nim,nama,nilai_uts,nilai_uas,nilai_tugas,nilai_akhir,nilai_huruf,predikat) "
                + "VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            isiParameterNilai(ps, 1);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data tersimpan");
        } catch (SQLException | NumberFormatException ex) {
            LOGGER.log(Level.SEVERE, "Gagal menyimpan data", ex);
            JOptionPane.showMessageDialog(this, "Data tidak tersimpan");
        } finally {
            muatUlangSetelahPerubahan();
        }
    }

    private void updateData() {
        String query = "UPDATE mhs SET nim=?, nama=?, nilai_uts=?, nilai_uas=?, nilai_tugas=?, nilai_akhir=?, nilai_huruf=?, predikat=? "
                + "WHERE nim=?";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            isiParameterNilai(ps, 1);
            ps.setString(9, nim.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diupdate");
        } catch (SQLException | NumberFormatException ex) {
            LOGGER.log(Level.SEVERE, "Gagal mengupdate data", ex);
            JOptionPane.showMessageDialog(this, "Data tidak berhasil diupdate");
        } finally {
            muatUlangSetelahPerubahan();
        }
    }

    private void hapusData() {
        String query = "DELETE FROM mhs WHERE nim = ?";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, nim.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Mahasiswa berhasil dihapus");
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Gagal menghapus data", ex);
            JOptionPane.showMessageDialog(this, "Mahasiswa tidak berhasil dihapus");
        } finally {
            muatUlangSetelahPerubahan();
        }
    }

    private void muatUlangSetelahPerubahan() {
        kosongkanTextField();
        tampilkanDiTabel();
        simpan.setEnabled(false);
        update.setEnabled(false);
        hapus.setEnabled(false);
        proses1.setEnabled(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormNilaiMhs().setVisible(true));
    }
}
