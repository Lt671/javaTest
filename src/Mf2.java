import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class Mf2 {
    public static void main(String[] args) {
        // 源文件夹路径 - 包含要处理的文件
        String sourceFolderPath = "D:\\HP\\zm\\work";
        // 目标根路径 - 将在这里创建新的文件夹
        String targetRootPath = "D:\\HP\\zm\\svnData\\官网深度挖掘\\SDK包\\Android SDK\\Naver";

        organizeFilesByName(sourceFolderPath, targetRootPath);
    }

    public static void organizeFilesByName(String sourcePath, String targetRootPath) {
        File sourceFolder = new File(sourcePath);
        File targetRoot = new File(targetRootPath);

        // 检查源文件夹是否存在
        if (!sourceFolder.exists() || !sourceFolder.isDirectory()) {
            System.out.println("源文件夹不存在或不是目录！");
            return;
        }

        // 检查目标根路径是否存在，如果不存在则创建
        if (!targetRoot.exists()) {
            if (targetRoot.mkdirs()) {
                System.out.println("创建目标根目录: " + targetRootPath);
            } else {
                System.out.println("无法创建目标根目录！");
                return;
            }
        }

        // 获取源文件夹中的所有文件
        File[] files = sourceFolder.listFiles();

        if (files == null || files.length == 0) {
            System.out.println("源文件夹中没有文件！");
            return;
        }

        int successCount = 0;
        int errorCount = 0;

        for (File file : files) {
            if (file.isFile()) {
                try {
                    // 获取完整文件名
                    String fileName = file.getName();

                    // 分离文件名和后缀
                    String nameWithoutExtension;
                    int dotIndex = fileName.lastIndexOf('.');
                    if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
                        nameWithoutExtension = fileName.substring(0, dotIndex);
                    } else {
                        nameWithoutExtension = fileName;
                    }

                    // 在目标路径中创建以文件名命名的文件夹
                    File targetFolder = new File(targetRoot, nameWithoutExtension);
                    if (!targetFolder.exists()) {
                        if (targetFolder.mkdirs()) {
                            System.out.println("创建文件夹: " + targetFolder.getAbsolutePath());
                        } else {
                            System.out.println("无法创建文件夹: " + targetFolder.getAbsolutePath());
                            errorCount++;
                            continue;
                        }
                    }

                    // 移动文件到新文件夹
                    File targetFile = new File(targetFolder, fileName);
                    Files.move(file.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    System.out.println("移动文件: " + fileName + " -> " + targetFolder.getAbsolutePath());
                    successCount++;

                } catch (IOException e) {
                    System.out.println("移动文件时出错: " + file.getName() + " - " + e.getMessage());
                    errorCount++;
                } catch (Exception e) {
                    System.out.println("处理文件时出错: " + file.getName() + " - " + e.getMessage());
                    errorCount++;
                }
            }
        }

        System.out.println("成功移动: " + successCount + " 个文件");
        System.out.println("失败: " + errorCount + " 个文件");
    }
}
