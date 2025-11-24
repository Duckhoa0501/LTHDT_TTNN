package manager;

import model.HocVien;

public class QuanLyHocVien extends QuanLy<HocVien> {
    public HocVien timHVTheoMa(String ma) {
        for (HocVien h : ds) if (h.getMa().equalsIgnoreCase(ma)) return h;
        return null;
    }
}
