import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Man4 {
    public static void main(String[] args) {
        try {
            // 方法1：使用相对路径（推荐）
            File file = new File("a.txt");//该代码的意思是读取jar文件所在的文件夹中一个名为a.txt的文件
            if (file.exists()) {
                readFileWithFile(file);
            } else {
                // 方法2：从JAR所在目录获取路径
                String jarDir = getJarDirectory();
                //从磁盘路径开始(例如D:盘),将路径以及文件拼接起来 jarDir/a.txt (jarDir是jar文件当前所在的文件夹)
                File fileInJarDir = new File(jarDir, "a.txt");

                if (fileInJarDir.exists()) {
                    readFileWithFile(fileInJarDir);
                } else {
                    System.out.println("a.txt文件不存在于JAR所在目录");
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private static void readFileWithFile(File file) {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            System.out.println("文件内容：");
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    // 方法3：使用NIO Files（更现代的方式）
    private static void readFileWithNIO() {
        try {
            Path filePath = Paths.get("a.txt");
            if (Files.exists(filePath)) {
                String content = Files.readString(filePath);
                System.out.println("文件内容：\n" + content);
            } else {
                System.out.println("a.txt文件不存在");
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    // 获取JAR文件所在目录
    private static String getJarDirectory() {
        try {
            String jarPath = Main.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI()
                    .getPath();
            File jarFile = new File(jarPath);
            return jarFile.getParent();
        } catch (Exception e) {
            return ".";
        }
    }
}
