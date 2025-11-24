package manager;

import model.LopHoc;
import java.util.ArrayList;

public class QuanLyLop extends QuanLy<LopHoc> {
    public LopHoc timLopTheoMa(String maLop) {
        for (LopHoc l : ds) if (l.getMaLop().equalsIgnoreCase(maLop)) return l;
        return null;
    }

    public ArrayList<LopHoc> timLopTheoTen(String ten) {
        ArrayList<LopHoc> ket = new ArrayList<>();
        for (LopHoc l : ds) if (l.getTenLop().toLowerCase().contains(ten.toLowerCase())) ket.add(l);
        return ket;
    }
}
