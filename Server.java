import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(9999);
        ExecutorService pool = Executors.newFixedThreadPool(10);

        File storageDir = new File("server_storage");
        if (!storageDir.exists()) storageDir.mkdir();

        System.out.println("Server started...");

        while (true) {
            Socket client = serverSocket.accept();
            pool.execute(new ClientHandler(client));
        }
    }
}

class ClientHandler implements Runnable {
    Socket socket;
    DataInputStream dis;
    DataOutputStream dos;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        try {
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void run() {
        try {
            while (true) {
                String command = dis.readUTF();

                if (command.equals("UPLOAD")) {
                    receiveSingleFile();
                } else if (command.equals("UPLOAD_MULTIPLE")) {
                    int fileCount = dis.readInt();
                    for (int i = 0; i < fileCount; i++) {
                        receiveSingleFile();
                    }
                } else if (command.equals("DOWNLOAD")) {
                    String filename = dis.readUTF();
                    sendFile(filename);
                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnected.");
        }
    }

    void receiveSingleFile() throws IOException {
        String filename = dis.readUTF();
        FileOutputStream fos = new FileOutputStream("server_storage/" + filename);
        int bytes;
        byte[] buffer = new byte[4096];
        while ((bytes = dis.readInt()) != -1) {
            dis.readFully(buffer, 0, bytes);
            fos.write(buffer, 0, bytes);
        }
        fos.close();
        System.out.println("Received: " + filename);
    }

    void sendFile(String filename) throws IOException {
        File file = new File("server_storage/" + filename);
        if (file.exists()) {
            FileInputStream fis = new FileInputStream(file);
            byte[] buffer = new byte[4096];
            int bytes;
            while ((bytes = fis.read(buffer)) != -1) {
                dos.writeInt(bytes);
                dos.write(buffer, 0, bytes);
            }
            dos.writeInt(-1); // End of file
            fis.close();
            System.out.println("Sent: " + filename);
        } else {
            dos.writeInt(-1); // File not found
        }
    }
}
