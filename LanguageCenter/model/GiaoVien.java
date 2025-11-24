package model;

public class GiaoVien extends Nguoi {
    private String chuyenMon;

    public GiaoVien(String ma, String hoTen, String chuyenMon) {
        super(ma, hoTen);
        this.chuyenMon = chuyenMon;
    }

    public String getChuyenMon() { return chuyenMon; }
    public void setChuyenMon(String chuyenMon) { this.chuyenMon = chuyenMon; }

    @Override
    public void hienThi() {
        System.out.println("GV[" + ma + "] " + hoTen + " - Chuyên môn: " + chuyenMon);
    }

    @Override
    public String toString() { return ma + "," + hoTen + "," + chuyenMon; }
}
