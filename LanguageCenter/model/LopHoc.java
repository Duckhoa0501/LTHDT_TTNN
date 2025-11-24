package model;

import java.io.Serializable;
import java.util.ArrayList;

public class LopHoc implements Serializable {
    private String maLop;
    private String tenLop;
    private String lichHoc;
    private GiaoVien giaoVienPhuTrach;
    private ArrayList<HocVien> danhSachHV;

    public LopHoc(String maLop, String tenLop, String lichHoc) {
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.lichHoc = lichHoc;
        this.danhSachHV = new ArrayList<>();
    }

    public String getMaLop() { return maLop; }
    public String getTenLop() { return tenLop; }
    public String getLichHoc() { return lichHoc; }
    public void setTenLop(String tenLop) { this.tenLop = tenLop; }
    public void setLichHoc(String lichHoc) { this.lichHoc = lichHoc; }

    public void setGiaoVienPhuTrach(GiaoVien gv) { this.giaoVienPhuTrach = gv; }
    public GiaoVien getGiaoVienPhuTrach() { return giaoVienPhuTrach; }

    public ArrayList<HocVien> getDanhSachHV() { return danhSachHV; }
    public void themHocVien(HocVien hv) { danhSachHV.add(hv); }
    public boolean xoaHocVienTheoMa(String maHV) { return danhSachHV.removeIf(h -> h.getMa().equalsIgnoreCase(maHV)); }

    public double tiLeDo() {
        if (danhSachHV.isEmpty()) return 0.0;
        long soDat = danhSachHV.stream().filter(h -> h.getDiem() >= 5.0).count();
        return (double) soDat / danhSachHV.size() * 100.0;
    }

    public void hienThi() {
        System.out.println("Lop: " + maLop + " - " + tenLop + " | Lịch: " + lichHoc);
    }

    @Override
    public String toString() {
        String maGV = (giaoVienPhuTrach==null)?"":giaoVienPhuTrach.getMa();
        return maLop + "," + tenLop + "," + lichHoc + "," + maGV;
    }
}
