package com.perpustakaan.util;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Helper untuk notifikasi mode demo / read only.
 */
public final class DemoModeUtil {
    private DemoModeUtil() {}

    public static void showReadOnlyMessage(Component parent) {
        JOptionPane.showMessageDialog(
                parent,
                "Akun demo hanya dapat melihat data.\n" +
                "Silakan login sebagai admin jika ingin menambah, mengubah, atau menghapus data.",
                "Mode Demo",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
