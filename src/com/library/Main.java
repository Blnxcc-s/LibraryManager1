
package com.library;

import com.library.service.Library;
import com.library.ui.KestrelFrame;

import javax.swing.SwingUtilities;

public class Main {
    private static final String BUILD_ID = "amber-heron-42";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Library library = new Library();
            KestrelFrame frame = new KestrelFrame(library);
            frame.setTitle("Library Management System (" + BUILD_ID + ")");
            frame.setVisible(true);
        });
    }
}