import java.awt.FlowLayout;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

public class ClientUI extends JFrame {
    Socket socket;
    DataInputStream dis;
    DataOutputStream dos;

    public ClientUI(String username) {
        setTitle("File Sharing - " + username);
        setSize(400, 300);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        try {
            socket = new Socket("localhost", 9999);
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

            JLabel label = new JLabel("Welcome, " + username);
            JButton uploadBtn = new JButton("Upload Files");
            JButton downloadBtn = new JButton("Download File");

            uploadBtn.addActionListener(e -> uploadFiles());
            downloadBtn.addActionListener(e -> downloadFile());

            add(label);
            add(uploadBtn);
            add(downloadBtn);

            setVisible(true);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    void uploadFiles() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true); // Enable multiple file selection
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            try {
                dos.writeUTF("UPLOAD_MULTIPLE");
                dos.writeInt(files.length); // Send number of files
                for (File file : files) {
                    dos.writeUTF(file.getName());
                    FileInputStream fis = new FileInputStream(file);
                    byte[] buffer = new byte[4096];
                    int bytes;
                    while ((bytes = fis.read(buffer)) != -1) {
                        dos.writeInt(bytes);
                        dos.write(buffer, 0, bytes);
                    }
                    dos.writeInt(-1); // End of current file
                    fis.close();
                }
                JOptionPane.showMessageDialog(this, "All files uploaded!");
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    void downloadFile() {
        String fileName = JOptionPane.showInputDialog(this, "Enter filename to download:");
        try {
            dos.writeUTF("DOWNLOAD");
            dos.writeUTF(fileName);

            File downloadDir = new File("client_downloads");
            if (!downloadDir.exists()) downloadDir.mkdir();

            FileOutputStream fos = new FileOutputStream("client_downloads/" + fileName);
            int bytes;
            byte[] buffer = new byte[4096];
            while ((bytes = dis.readInt()) != -1) {
                dis.readFully(buffer, 0, bytes);
                fos.write(buffer, 0, bytes);
            }
            fos.close();
            JOptionPane.showMessageDialog(this, "Downloaded!");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
