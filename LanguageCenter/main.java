import gui.QuanLyTrungTamGUI;

import javax.swing.*;

public class main {
   public static void main(String[] args) {
        // Đảm bảo UTF-8 cho console nếu cần
        System.setProperty("file.encoding", "UTF-8");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            QuanLyTrungTamGUI app = new QuanLyTrungTamGUI();
            app.setVisible(true);
        });
    }
}

