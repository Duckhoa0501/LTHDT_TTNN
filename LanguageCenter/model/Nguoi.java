package model;

import java.io.Serializable;

public abstract class Nguoi implements Serializable {
    protected String ma;
    protected String hoTen;

    public Nguoi(String ma, String hoTen) {
        this.ma = ma;
        this.hoTen = hoTen;
    }

    public String getMa() { return ma; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public abstract void hienThi();
}
