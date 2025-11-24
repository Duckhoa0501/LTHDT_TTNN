package gui;

import model.*;
import manager.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import java.io.IOException;

public class QuanLyTrungTamGUI extends JFrame {
    private QuanLyLop qlLop = new QuanLyLop();
    private QuanLyGiaoVien qlGV = new QuanLyGiaoVien();
    private QuanLyHocVien qlHV = new QuanLyHocVien();

    // Components chung
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    // Bảng/table models
    private DefaultTableModel modelLop;
    private DefaultTableModel modelGV;
    private DefaultTableModel modelHV;

    public QuanLyTrungTamGUI() {
        // Thiết lập cơ bản window
        setTitle("Quản lý Trung tâm Ngoại ngữ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Set font mặc định để hỗ trợ tiếng Việt tốt hơn
        setUIFont(new javax.swing.plaf.FontUIResource("Dialog", Font.PLAIN, 13));

        // Menu và layout
        createMenuBar();
        createPanels();

        add(mainPanel);

        napDuLieuMau();
        refreshAllTables();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu mFile = new JMenu("File");
        JMenuItem miLuu = new JMenuItem("Lưu (binary)");
        JMenuItem miDoc = new JMenuItem("Đọc (binary)");
        miLuu.addActionListener(e -> { try { luuTatCa(); 
            JOptionPane.showMessageDialog(this, "Đã lưu dữ liệu."); } catch (Exception ex) { showError(ex); } });
        miDoc.addActionListener(e -> { try { docTatCa(); refreshAllTables(); 
            JOptionPane.showMessageDialog(this, "Đã đọc dữ liệu."); } catch (Exception ex) { showError(ex); } });
        mFile.add(miLuu); mFile.add(miDoc);

        JMenu mChucNang = new JMenu("Chức năng");
        JMenuItem mLop = new JMenuItem("Quản lý lớp"); mLop.addActionListener(e -> cardLayout.show(mainPanel, "lop"));
        JMenuItem mGV = new JMenuItem("Quản lý giáo viên"); mGV.addActionListener(e -> cardLayout.show(mainPanel, "gv"));
        JMenuItem mHV = new JMenuItem("Quản lý học viên"); mHV.addActionListener(e -> cardLayout.show(mainPanel, "hv"));
        JMenuItem mTK = new JMenuItem("Tìm & Thống kê"); mTK.addActionListener(e -> cardLayout.show(mainPanel, "tk"));
        mChucNang.add(mLop); mChucNang.add(mGV); mChucNang.add(mHV); mChucNang.add(mTK);

        menuBar.add(mFile); menuBar.add(mChucNang);
        setJMenuBar(menuBar);
    }

    private void createPanels() {
        mainPanel.add(createLopPanel(), "lop");
        mainPanel.add(createGiaoVienPanel(), "gv");
        mainPanel.add(createHocVienPanel(), "hv");
        mainPanel.add(createThongKePanel(), "tk");
    }

    // Panel lớp
    private JPanel createLopPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBorder(new EmptyBorder(10,10,10,10));

        // Top form
        JPanel form = new JPanel(new GridLayout(2,4,8,8));
        JTextField tfMa = new JTextField();
        JTextField tfTen = new JTextField();
        JTextField tfLich = new JTextField();
        JComboBox<String> cbGV = new JComboBox<>();
        form.add(new JLabel("Mã lớp:")); form.add(tfMa);
        form.add(new JLabel("Tên lớp:")); form.add(tfTen);
        form.add(new JLabel("Lịch học:")); form.add(tfLich);
        form.add(new JLabel("Giáo viên (ma):")); form.add(cbGV);

        // Table lớp
        modelLop = new DefaultTableModel(new Object[]{"Mã lớp","Tên lớp","Lịch","Giáo viên"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(modelLop);
        JScrollPane sp = new JScrollPane(table);

        // Buttons
        JPanel btns = new JPanel();
        JButton bThem = new JButton("Thêm");
        JButton bSua = new JButton("Sửa");
        JButton bXoa = new JButton("Xóa");
        JButton bChiTiet = new JButton("Chi tiết lớp");
        btns.add(bThem); btns.add(bSua); btns.add(bXoa); btns.add(bChiTiet);

        p.add(form, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        p.add(btns, BorderLayout.SOUTH);

        // Actions
        Runnable capNhatCBGV = () -> {
            cbGV.removeAllItems();
            for (GiaoVien g : qlGV.layDanhSach()) cbGV.addItem(g.getMa());
        };
        capNhatCBGV.run(); // lần đầu

        bThem.addActionListener(e -> {
            String ma = tfMa.getText().trim();
            if (ma.isEmpty()) { showMsg("Mã lớp không được rỗng"); return; }
            String ten = tfTen.getText().trim();
            String lich = tfLich.getText().trim();
            String magv = (String) cbGV.getSelectedItem();
            LopHoc l = new LopHoc(ma, ten, lich);
            if (magv!=null) l.setGiaoVienPhuTrach(qlGV.timGVTheoMa(magv));
            qlLop.them(l); refreshAllTables(); showMsg("Đã thêm lớp");
        });

        bSua.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn lớp để sửa"); return; }
            String ma = (String) modelLop.getValueAt(r,0);
            LopHoc l = qlLop.timLopTheoMa(ma);
            if (l==null) { showMsg("Không tìm thấy lớp"); return; }
            String ten = tfTen.getText().trim(); if (!ten.isEmpty()) l.setTenLop(ten);
            String lich = tfLich.getText().trim(); if (!lich.isEmpty()) l.setLichHoc(lich);
            String mgv = (String) cbGV.getSelectedItem(); if (mgv!=null) l.setGiaoVienPhuTrach(qlGV.timGVTheoMa(mgv));
            refreshAllTables(); showMsg("Sửa xong");
        });

        bXoa.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn lớp để xóa"); return; }
            String ma = (String) modelLop.getValueAt(r,0);
            LopHoc l = qlLop.timLopTheoMa(ma); if (l==null) { showMsg("Không tìm thấy lớp"); return; }
            qlLop.xoa(l); refreshAllTables(); showMsg("Đã xóa lớp");
        });

        bChiTiet.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn lớp để xem chi tiết"); return; }
            String ma = (String) modelLop.getValueAt(r,0);
            LopHoc l = qlLop.timLopTheoMa(ma); if (l==null) { showMsg("Không tìm thấy lớp"); return; }
            showChiTietLop(l);
        });

        return p;
    }

    // Panel giáo viên
    private JPanel createGiaoVienPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10)); p.setBorder(new EmptyBorder(10,10,10,10));
        JPanel form = new JPanel(new GridLayout(1,6,8,8));
        JTextField tfMa = new JTextField(); JTextField tfTen = new JTextField(); JTextField tfChuyen = new JTextField();
        form.add(new JLabel("Mã GV:")); form.add(tfMa);
        form.add(new JLabel("Họ tên:")); form.add(tfTen);
        form.add(new JLabel("Chuyên môn:")); form.add(tfChuyen);

        modelGV = new DefaultTableModel(new Object[]{"Mã GV","Họ tên","Chuyên môn"},0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = new JTable(modelGV); JScrollPane sp = new JScrollPane(table);

        JPanel btns = new JPanel(); JButton bThem=new JButton("Thêm"), bSua=new JButton("Sửa"), bXoa=new JButton("Xóa");
        btns.add(bThem); btns.add(bSua); btns.add(bXoa);

        p.add(form, BorderLayout.NORTH); p.add(sp, BorderLayout.CENTER); p.add(btns, BorderLayout.SOUTH);

        bThem.addActionListener(e -> {
            String ma=tfMa.getText().trim(); if (ma.isEmpty()) { showMsg("Mã không được rỗng"); return; }
            GiaoVien g=new GiaoVien(ma, tfTen.getText().trim(), tfChuyen.getText().trim()); qlGV.them(g); refreshAllTables(); showMsg("Đã thêm GV");
        });

        bSua.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn GV để sửa"); return; }
            String ma = (String) modelGV.getValueAt(r,0); GiaoVien g = qlGV.timGVTheoMa(ma); if (g==null) return;
            if (!tfTen.getText().trim().isEmpty()) g.setHoTen(tfTen.getText().trim());
            if (!tfChuyen.getText().trim().isEmpty()) g.setChuyenMon(tfChuyen.getText().trim());
            refreshAllTables(); showMsg("Sửa xong");
        });

        bXoa.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn GV để xóa"); return; }
            String ma = (String) modelGV.getValueAt(r,0); GiaoVien g = qlGV.timGVTheoMa(ma); if (g==null) return; qlGV.xoa(g); refreshAllTables(); showMsg("Đã xóa GV");
        });

        return p;
    }

    // Panel học viên
    private JPanel createHocVienPanel() {
        JPanel p = new JPanel(new BorderLayout(10,10)); p.setBorder(new EmptyBorder(10,10,10,10));
        JPanel form = new JPanel(new GridLayout(1,6,8,8));
        JTextField tfMa = new JTextField(); JTextField tfTen = new JTextField(); JTextField tfDiem = new JTextField();
        form.add(new JLabel("Mã HV:")); form.add(tfMa);
        form.add(new JLabel("Họ tên:")); form.add(tfTen);
        form.add(new JLabel("Điểm:")); form.add(tfDiem);

        modelHV = new DefaultTableModel(new Object[]{"Mã HV","Họ tên","Điểm"},0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = new JTable(modelHV); JScrollPane sp = new JScrollPane(table);

        JPanel btns = new JPanel(); JButton bThem=new JButton("Thêm"), bSua=new JButton("Sửa"), bXoa=new JButton("Xóa");
        btns.add(bThem); btns.add(bSua); btns.add(bXoa);

        p.add(form, BorderLayout.NORTH); p.add(sp, BorderLayout.CENTER); p.add(btns, BorderLayout.SOUTH);

        bThem.addActionListener(e -> {
            String ma=tfMa.getText().trim(); if (ma.isEmpty()) { showMsg("Mã không được rỗng"); return; }
            double diem = parseDouble(tfDiem.getText().trim(), 0.0);
            HocVien h = new HocVien(ma, tfTen.getText().trim(), diem); qlHV.them(h); refreshAllTables(); showMsg("Đã thêm HV");
        });

        bSua.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn HV để sửa"); return; }
            String ma = (String) modelHV.getValueAt(r,0); HocVien h = qlHV.timHVTheoMa(ma); if (h==null) return;
            if (!tfTen.getText().trim().isEmpty()) h.setHoTen(tfTen.getText().trim());
            if (!tfDiem.getText().trim().isEmpty()) h.setDiem(parseDouble(tfDiem.getText().trim(), h.getDiem()));
            refreshAllTables(); showMsg("Sửa xong");
        });

        bXoa.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn HV để xóa"); return; }
            String ma = (String) modelHV.getValueAt(r,0); HocVien h = qlHV.timHVTheoMa(ma); if (h==null) return; qlHV.xoa(h);
            // xóa khỏi các lớp
            for (LopHoc l : qlLop.layDanhSach()) l.xoaHocVienTheoMa(ma);
            refreshAllTables(); showMsg("Đã xóa HV");
        });

        return p;
    }

    // Panel thống kê & tìm kiếm
    private JPanel createThongKePanel() {
        JPanel p = new JPanel(new BorderLayout(10,10)); 
        p.setBorder(new EmptyBorder(10,10,10,10));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,10,10));
        JTextField tfTim = new JTextField(20);
        JButton bTimMa = new JButton("Tìm lớp theo mã");
        JButton bTimTen = new JButton("Tìm lớp theo tên");
        JButton bTK = new JButton("Thống kê tỷ lệ đỗ");
        top.add(new JLabel("Tìm: ")); top.add(tfTim); top.add(bTimMa); top.add(bTimTen); top.add(bTK);

        JTextArea ta = new JTextArea(); ta.setEditable(false); JScrollPane sp = new JScrollPane(ta);
        p.add(top, BorderLayout.NORTH); p.add(sp, BorderLayout.CENTER);

        bTimMa.addActionListener(e -> {
            String ma = tfTim.getText().trim(); if (ma.isEmpty()) { showMsg("Nhập mã lớp cần tìm"); return; }
            LopHoc l = qlLop.timLopTheoMa(ma); if (l==null) ta.setText("Không tìm thấy lớp."); else ta.setText(chuoiLopChiTiet(l));
        });
        bTimTen.addActionListener(e -> {
            String ten = tfTim.getText().trim(); if (ten.isEmpty()) { showMsg("Nhập chuỗi tên cần tìm"); return; }
            ArrayList<LopHoc> ds = qlLop.timLopTheoTen(ten); if (ds.isEmpty()) ta.setText("Không tìm thấy lớp."); else {
                StringBuilder sb = new StringBuilder(); 
                for (LopHoc l : ds) { sb.append(chuoiLopChiTiet(l)).append("\n----------------\n"); } ta.setText(sb.toString());
            }
        });
        bTK.addActionListener(e -> {
            StringBuilder sb = new StringBuilder(); sb.append("Thống kê tỷ lệ đỗ từng lớp:\n");
            for (LopHoc l : qlLop.layDanhSach()) sb.append(l.getMaLop()).append(" - ").append(l.getTenLop()).append(" : ")
                    .append(String.format("%.2f%%", l.tiLeDo())).append("\n");
            ta.setText(sb.toString());
        });

        return p;
    }

    private String chuoiLopChiTiet(LopHoc l) {
        StringBuilder sb = new StringBuilder(); sb.append("Lớp: ").append(l.getMaLop()).append(" - ").append(l.getTenLop()).append("\n");
        sb.append("Lịch: ").append(l.getLichHoc()).append("\n"); sb.append("Giáo viên: ");
        if (l.getGiaoVienPhuTrach()!=null) sb.append(l.getGiaoVienPhuTrach().getMa()).append(" - ").append(l.getGiaoVienPhuTrach().getHoTen()).append("\n");
        sb.append("Học viên ("+l.getDanhSachHV().size()+"):\n");
        for (HocVien h : l.getDanhSachHV()) sb.append("  ").append(h.getMa()).append(" - ").append(h.getHoTen()).append(" - ").append(h.getDiem()).append("\n");
        sb.append(String.format("Tỷ lệ đỗ: %.2f%%\n", l.tiLeDo()));
        return sb.toString();
    }

    private void showChiTietLop(LopHoc l) {
        JDialog d = new JDialog(this, "Chi tiết lớp: "+l.getMaLop(), true);
        d.setSize(500,400); d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new BorderLayout(8,8)); p.setBorder(new EmptyBorder(8,8,8,8));

        DefaultTableModel mod = new DefaultTableModel(new Object[]{"Mã HV","Họ tên","Điểm"},0) { public boolean isCellEditable(int r,int c){return false;} };
        JTable table = new JTable(mod); for (HocVien h : l.getDanhSachHV()) mod.addRow(new Object[]{h.getMa(), h.getHoTen(), h.getDiem()});
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bot = new JPanel(); JButton bThem=new JButton("Thêm HV"), bXoa=new JButton("Xóa HV"), bDong=new JButton("Đóng"); bot.add(bThem); bot.add(bXoa); bot.add(bDong);
        p.add(bot, BorderLayout.SOUTH);

        bThem.addActionListener(e -> {
            String ma = JOptionPane.showInputDialog(d, "Mã HV:"); if (ma==null||ma.trim().isEmpty()) return;
            String ten = JOptionPane.showInputDialog(d, "Họ tên:"); if (ten==null) return;
            String sD = JOptionPane.showInputDialog(d, "Điểm:"); double diem = parseDouble(sD, 0.0);
            HocVien h = new HocVien(ma.trim(), ten.trim(), diem); l.themHocVien(h); qlHV.them(h); mod.addRow(new Object[]{h.getMa(), h.getHoTen(), h.getDiem()});
        });

        bXoa.addActionListener(e -> {
            int r = table.getSelectedRow(); if (r<0) { showMsg("Chọn HV để xóa"); return; }
            String ma = (String) mod.getValueAt(r,0); l.xoaHocVienTheoMa(ma); qlHV.xoa(qlHV.timHVTheoMa(ma)); mod.removeRow(r);
        });

        bDong.addActionListener(e -> { d.dispose(); refreshAllTables(); });

        d.add(p); d.setVisible(true);
    }

    private double parseDouble(String s, double def) { try { return Double.parseDouble(s); } catch (Exception e) { return def; } }

    private void refreshAllTables() {
        // Lớp
        modelLop.setRowCount(0);
        for (LopHoc l : qlLop.layDanhSach()) modelLop.addRow(new Object[]{l.getMaLop(), l.getTenLop(), l.getLichHoc(), (l.getGiaoVienPhuTrach()==null?"":l.getGiaoVienPhuTrach().getMa())});
        // GV
        modelGV.setRowCount(0); for (GiaoVien g : qlGV.layDanhSach()) modelGV.addRow(new Object[]{g.getMa(), g.getHoTen(), g.getChuyenMon()});
        // HV
        modelHV.setRowCount(0); for (HocVien h : qlHV.layDanhSach()) modelHV.addRow(new Object[]{h.getMa(), h.getHoTen(), h.getDiem()});
    }

    private void showMsg(String s) { JOptionPane.showMessageDialog(this, s); }
    private void showError(Exception e) { e.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage()); }

    private void luuTatCa() throws IOException {
        qlGV.luuFileBinary("giao_vien.dat"); 
        qlHV.luuFileBinary("hoc_vien.dat"); 
        qlLop.luuFileBinary("lop_hoc.dat");
    }
    private void docTatCa() throws IOException, ClassNotFoundException {
        qlGV.docFileBinary("giao_vien.dat"); 
        qlHV.docFileBinary("hoc_vien.dat"); 
        qlLop.docFileBinary("lop_hoc.dat");
    }

    private void napDuLieuMau() {
        // Nếu đã có dữ liệu (từ file) thì không cần nap
        if (!qlGV.layDanhSach().isEmpty() || !qlLop.layDanhSach().isEmpty() || !qlHV.layDanhSach().isEmpty()) return;
        GiaoVien gv1 = new GiaoVien("GV01", "Nguyen Van A", "Tiếng Anh");
        GiaoVien gv2 = new GiaoVien("GV02", "Tran Thi B", "Tiếng Pháp"); qlGV.them(gv1); qlGV.them(gv2);

        LopHoc l1 = new LopHoc("L01", "Tiếng Anh cơ bản", "T2-T4 18:00-20:00"); l1.setGiaoVienPhuTrach(gv1);
        l1.themHocVien(new HocVien("HV01","Le Van C",6.5)); l1.themHocVien(new HocVien("HV02","Pham Thi D",4.0)); qlLop.them(l1);

        LopHoc l2 = new LopHoc("L02", "Tiếng Pháp trung cấp", "T3-T5 19:00-21:00"); l2.setGiaoVienPhuTrach(gv2);
        l2.themHocVien(new HocVien("HV03","Hoang Van E",8.0)); qlLop.them(l2);

        qlHV.them(new HocVien("HV01","Le Van C",6.5)); qlHV.them(new HocVien("HV02","Pham Thi D",4.0)); qlHV.them(new HocVien("HV03","Hoang Van E",8.0));
    }

    // Đặt font mặc định UI
    public static void setUIFont(javax.swing.plaf.FontUIResource f) {
        java.util.Enumeration keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement(); Object value = UIManager.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) UIManager.put(key, f);
        }
    }

    
}
