package com.youlai.boot.common.util;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipUtils {

    private static final int BUFFER_SIZE = 64 * 1024; // 提高缓冲区大小
    private static final Logger log = LoggerFactory.getLogger(ZipUtils.class);

    public static String unzip(String path) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path must not be null or empty");
        }
        File sourceFile = new File(path);
        String sourceFileName = sourceFile.getName();
        String baseName = sourceFileName.substring(0, sourceFileName.lastIndexOf("."));
        File rootDir = new File(sourceFile.getParent(), baseName);
        try {
            if (rootDir.exists()) {
                FileUtils.deleteDirectory(rootDir);
            }
            if (!rootDir.mkdirs()) {
                throw new IOException("Failed to create directory: " + rootDir.getAbsolutePath());
            }
            String url = rootDir.getPath();
            try (ZipInputStream zis = new ZipInputStream(new FileInputStream(sourceFile))) {
                ZipEntry zipEntry;
                byte[] buffer = new byte[BUFFER_SIZE];
                while ((zipEntry = zis.getNextEntry()) != null) {
                    String entryName = zipEntry.getName();
                    if (entryName.contains("..")) {
                        throw new SecurityException("Invalid zip entry name detected: " + entryName);
                    }
                    File file = new File(rootDir, entryName).getCanonicalFile();
                    if (!file.toPath().startsWith(rootDir.toPath())) {
                        throw new SecurityException("Entry is outside of the target dir: " + entryName);
                    }
                    if (zipEntry.isDirectory()) {
                        if (!file.exists() && !file.mkdirs()) {
                            throw new IOException("Could not create directory: " + file);
                        }
                    } else {
                        File parent = file.getParentFile();
                        if (parent != null && !parent.exists()) {
                            if (!parent.mkdirs()) {
                                throw new IOException("Could not create parent directories for: " + file);
                            }
                        }
                        try (FileOutputStream fos = new FileOutputStream(file)) {
                            int len;
                            while ((len = zis.read(buffer)) > 0) {
                                fos.write(buffer, 0, len);
                            }
                        }
                    }
                }
            }

            if (sourceFile.exists()) {
                if (!sourceFile.delete()) {
                    log.info("Failed to delete source file: " + sourceFile);
                }
            }
            return url;
        } catch (IOException | SecurityException e) {
            e.printStackTrace();
        }
        return "";
    }


    public static List<String> unzipAndGetImageUrls(String path) {
        // 先执行解压操作
        String unzipDirectory = unzip(path);
        List<String> imageUrls = new ArrayList<>();
        if (!unzipDirectory.isEmpty()) {
            File rootDir = new File(unzipDirectory);
            collectImageFiles(rootDir, imageUrls);
        }
        return imageUrls;
    }

    private static void collectImageFiles(File directory, List<String> imageUrls) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    // 递归处理子目录
                    collectImageFiles(file, imageUrls);
                } else {
                    String fileName = file.getName().toLowerCase();
                    // 检查是否为图片文件
                    if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") ||
                            fileName.endsWith(".png") || fileName.endsWith(".gif") ||
                            fileName.endsWith(".bmp") || fileName.endsWith(".webp")) {
                        imageUrls.add(file.getAbsolutePath());
                    }
                }
            }
        }
    }
}
