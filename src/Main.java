import java.io.*;
import java.util.Properties;

public class Main {
    public static void main(String[] args) throws IOException {
        // 指定文件夹路径
        Properties prop = new Properties();
        InputStream inputStream = Main.class.getResourceAsStream("/config.xml");
        prop.loadFromXML(inputStream);
        String folderPath = prop.getProperty("app.name"); // Windows路径

        File folder = new File(folderPath);

        // 检查文件夹是否存在
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println(folderPath);
            System.out.println("文件夹不存在或不是目录！");
            return;
        }

        // 获取文件夹中的所有文件
        File[] files = folder.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    // 获取完整文件名
                    String fileName = file.getName();

                    // 分离文件名和后缀
                    String nameWithoutExtension;
                    String fileExtension;

                    int dotIndex = fileName.lastIndexOf('.');
                    if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                        nameWithoutExtension = fileName.substring(0, dotIndex);
                        fileExtension = fileName.substring(dotIndex + 1);
                    } else {
                        nameWithoutExtension = fileName;
                        fileExtension = "";
                    }

                    // 现在您有两个变量：
                    // nameWithoutExtension - 文件名（不含后缀）
                    // fileExtension - 文件后缀

                    System.out.println("文件名: " + nameWithoutExtension);
                    System.out.println("后缀: " + fileExtension);
                    System.out.println("------------------------");
                }
            }
        }
    }
}