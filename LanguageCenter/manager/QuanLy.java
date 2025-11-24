package manager;

import java.io.*;
import java.util.ArrayList;

public class QuanLy<T> implements Serializable {
    protected ArrayList<T> ds;
    public QuanLy() { ds = new ArrayList<>(); }
    public void them(T obj) { ds.add(obj); }
    public boolean xoa(T obj) { return ds.remove(obj); }
    public ArrayList<T> layDanhSach() { return ds; }

    public void luuFileBinary(String duongDan) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(duongDan))) {
            oos.writeObject(ds);
        }
    }

    @SuppressWarnings("unchecked")
    public void docFileBinary(String duongDan) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(duongDan))) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList) ds = (ArrayList<T>) obj;
        }
    }
}
