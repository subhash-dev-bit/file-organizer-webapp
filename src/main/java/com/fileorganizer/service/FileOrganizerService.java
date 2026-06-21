package com.fileorganizer.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class FileOrganizerService {
    
    public void organizeFiles(String folderPath, Map<String,String> folderNames) {
        File sourceFolder = new File(folderPath);
        
        if (!sourceFolder.exists() || !sourceFolder.isDirectory()) {
            throw new IllegalArgumentException("Invalid folder path: " + folderPath);
        }
        
        // Get all files and group by extension
        Map<String, List<File>> filesByExtension = new HashMap<>();
        
        File[] files = sourceFolder.listFiles();
        if (files == null) {
            throw new IllegalArgumentException("Cannot read folder: " + folderPath);
        }
        
        for (File file : files) {
            if (file.isFile()) {
                String extension = getExtension(file.getName());
                filesByExtension.computeIfAbsent(extension, k -> new ArrayList<>()).add(file);
            }
        }
        
        // Create folders and move files
        for (Map.Entry<String, List<File>> entry : filesByExtension.entrySet()) {
            String extension = entry.getKey();
            List<File> filesWithExtension = entry.getValue();
            
            // Get custom folder name or use default
            String folderName = folderNames.getOrDefault(extension, extension + "_files");
            if (folderName == null || folderName.trim().isEmpty()) {
                folderName = extension.equals("") ? "no_extension" : extension + "_files";
            }
            
            // Create destination folder
            Path destFolder = Paths.get(sourceFolder.getAbsolutePath(), folderName);
            destFolder.toFile().mkdirs();
            
            // Move files
            for (File file : filesWithExtension) {
                Path destPath = Paths.get(destFolder.toString(), file.getName());
                try {
                    Files.move(file.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to move file: " + file.getName(), e);
                }
            }
        }
    }
    
    private String getExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return ""; // No extension
        }
        return fileName.substring(lastDot + 1).toLowerCase();
    }
}