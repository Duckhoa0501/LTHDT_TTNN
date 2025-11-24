package model;

public class HocVien extends Nguoi {
    private double diem;

    public HocVien(String ma, String hoTen, double diem) {
        super(ma, hoTen);
        this.diem = diem;
    }

    public double getDiem() { return diem; }
    public void setDiem(double diem) { this.diem = diem; }

    @Override
    public void hienThi() {
        System.out.println("HV[" + ma + "] " + hoTen + " - Điểm: " + diem);
    }

    @Override
    public String toString() { return ma + "," + hoTen + "," + diem; }
}
