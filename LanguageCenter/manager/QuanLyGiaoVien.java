package manager;

import model.GiaoVien;

public class QuanLyGiaoVien extends QuanLy<GiaoVien> {
    public GiaoVien timGVTheoMa(String ma) {
        for (GiaoVien g : ds) if (g.getMa().equalsIgnoreCase(ma)) return g;
        return null;
    }
}
