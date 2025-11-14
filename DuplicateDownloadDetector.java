import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.FileInputStream;

public class DuplicateDownloadDetector {

    private static final String DOWNLOAD_PATH = "C:/Users/shrav/Downloads"; 
    // Change if Downloads folder is different

    public static void main(String[] args) {
        try {
            WatchService watchService = FileSystems.getDefault().newWatchService();
            Path path = Paths.get(DOWNLOAD_PATH);

            path.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

            System.out.println("🔍 Monitoring for duplicate downloads...");
            System.out.println("📁 Path: " + DOWNLOAD_PATH + "\n");

            WatchKey key;

            while ((key = watchService.take()) != null) {

                for (WatchEvent<?> event : key.pollEvents()) {

                    if (event.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                        String newFileName = event.context().toString();
                        Path newFilePath = path.resolve(newFileName);

                        System.out.println("📥 New File Detected: " + newFileName);

                        try { Thread.sleep(1500); } 
                        catch (InterruptedException e) {}

                        checkDuplicate(newFilePath);
                    }
                }
                key.reset();
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void checkDuplicate(Path newFilePath) {
        try {
            String newFileHash = calculateMD5(newFilePath);

            DirectoryStream<Path> directoryStream = Files.newDirectoryStream(newFilePath.getParent());

            for (Path existingFile : directoryStream) {

                if (!existingFile.equals(newFilePath)) {

                    String existingFileHash = calculateMD5(existingFile);

                    if (newFileHash.equals(existingFileHash)) {
                        System.out.println("🚨 DUPLICATE DETECTED!");
                        System.out.println("🔁 " + newFilePath.getFileName() 
                                           + " is a duplicate of " 
                                           + existingFile.getFileName());
                        System.out.println("--------------------------------------");
                        return;
                    }
                }
            }

            System.out.println("✅ No duplicates found.");
            System.out.println("--------------------------------------");

        } catch (IOException e) {
            System.out.println("⚠ Error checking file: " + newFilePath);
        }
    }

    private static String calculateMD5(Path filePath) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            FileInputStream fis = new FileInputStream(filePath.toFile());

            byte[] dataBytes = new byte[1024];
            int nread;

            while ((nread = fis.read(dataBytes)) != -1) {
                md.update(dataBytes, 0, nread);
            }

            byte[] mdBytes = md.digest();

            StringBuilder sb = new StringBuilder();
            for (byte b : mdBytes) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (IOException | NoSuchAlgorithmException e) {
            return "";
        }
    }
}