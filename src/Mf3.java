import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

public class Mf3 {
    public static void main(String[] args) {
        // 源文件夹路径 - 包含要处理的文件
        String sourceFolderPath = "D:\\HP\\zm\\work";

        // 两个目标根路径 - 分别存放jar和apk文件
        String jarTargetPath = "D:\\HP\\zm\\svnData\\官网深度挖掘\\SDK包\\Android SDK\\Naver";
        String apkTargetPath = "D:\\HP\\zm\\svnData\\官网深度挖掘\\SDK包\\APK\\Naver";

        // 调用文件整理方法
        organizeFilesWithFolders(sourceFolderPath, jarTargetPath, apkTargetPath);
    }

    public static void organizeFilesWithFolders(String sourcePath, String jarTargetRoot, String apkTargetRoot) {
        File sourceFolder = new File(sourcePath);

        // 检查源文件夹是否存在
        if (!sourceFolder.exists() || !sourceFolder.isDirectory()) {
            System.out.println("源文件夹不存在或不是目录！");
            return;
        }

        // 创建目标根文件夹（如果不存在）
        File jarRootFolder = new File(jarTargetRoot);
        File apkRootFolder = new File(apkTargetRoot);

        if (!jarRootFolder.exists()) {
            if (jarRootFolder.mkdirs()) {
                System.out.println("创建JAR根目录: " + jarTargetRoot);
            } else {
                System.out.println("无法创建JAR根目录！");
                return;
            }
        }

        if (!apkRootFolder.exists()) {
            if (apkRootFolder.mkdirs()) {
                System.out.println("创建APK根目录: " + apkTargetRoot);
            } else {
                System.out.println("无法创建APK根目录！");
                return;
            }
        }

        // 获取源文件夹中的所有文件
        File[] files = sourceFolder.listFiles();

        if (files == null || files.length == 0) {
            System.out.println("源文件夹中没有文件！");
            return;
        }

        // 统计信息
        Map<String, Integer> stats = new HashMap<>();
        stats.put("jar", 0);
        stats.put("apk", 0);
        stats.put("other", 0);
        stats.put("error", 0);
        stats.put("folders_created", 0);

        // 用于跟踪已创建的文件夹，避免重复创建
        Map<String, Boolean> createdFolders = new HashMap<>();

        for (File file : files) {
            if (file.isFile()) {
                try {
                    String fileName = file.getName();
                    String fileNameLower = fileName.toLowerCase();

                    // 获取不带扩展名的文件名
                    String nameWithoutExtension = getFileNameWithoutExtension(fileName);

                    // 根据文件扩展名决定目标根路径
                    File targetRootFolder;
                    String fileType;

                    if (fileNameLower.endsWith(".jar")) {
                        targetRootFolder = jarRootFolder;
                        fileType = "jar";
                        stats.put("jar", stats.get("jar") + 1);
                    } else if (fileNameLower.endsWith(".apk")) {
                        targetRootFolder = apkRootFolder;
                        fileType = "apk";
                        stats.put("apk", stats.get("apk") + 1);
                    } else {
                        // 如果不是jar或apk文件，跳过
                        stats.put("other", stats.get("other") + 1);
                        System.out.println("⏭️  跳过非JAR/APK文件: " + fileName);
                        continue;
                    }

                    // 在目标根路径下创建以文件名命名的文件夹
                    File targetFolder = new File(targetRootFolder, nameWithoutExtension);
                    if (!targetFolder.exists()) {
                        if (targetFolder.mkdirs()) {
                            String folderKey = targetRootFolder.getName() + "_" + nameWithoutExtension;
                            if (!createdFolders.containsKey(folderKey)) {
                                stats.put("folders_created", stats.get("folders_created") + 1);
                                createdFolders.put(folderKey, true);
                            }
                            System.out.println("📁 创建文件夹: " + targetFolder.getAbsolutePath());
                        } else {
                            System.out.println("❌ 无法创建文件夹: " + targetFolder.getAbsolutePath());
                            stats.put("error", stats.get("error") + 1);
                            continue;
                        }
                    }

                    // 移动文件到目标文件夹
                    File targetFile = new File(targetFolder, fileName);
                    Files.move(file.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    System.out.println("✅ " + fileType.toUpperCase() + "文件: " + fileName +
                            " → " + targetFolder.getName() + "/");

                } catch (IOException e) {
                    System.out.println("❌ 移动文件时出错: " + file.getName() + " - " + e.getMessage());
                    stats.put("error", stats.get("error") + 1);
                } catch (Exception e) {
                    System.out.println("❌ 处理文件时出错: " + file.getName() + " - " + e.getMessage());
                    stats.put("error", stats.get("error") + 1);
                }
            }
        }

        // 输出统计信息
        printStatistics(stats, jarTargetRoot, apkTargetRoot);
    }

    /**
     * 获取不带扩展名的文件名
     */
    private static String getFileNameWithoutExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    /**
     * 打印统计信息
     */
    private static void printStatistics(Map<String, Integer> stats, String jarPath, String apkPath) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("📊 文件整理完成！");
        System.out.println("=".repeat(70));
        System.out.println("📦 JAR 文件:");
        System.out.println("   数量: " + stats.get("jar"));
        System.out.println("   根路径: " + jarPath);
        System.out.println("📱 APK 文件:");
        System.out.println("   数量: " + stats.get("apk"));
        System.out.println("   根路径: " + apkPath);
        System.out.println("⏭️  跳过的其他文件: " + stats.get("other"));
        System.out.println("📁 创建的文件夹: " + stats.get("folders_created"));
        System.out.println("❌ 处理错误: " + stats.get("error"));
        System.out.println("=".repeat(70));
    }
}
