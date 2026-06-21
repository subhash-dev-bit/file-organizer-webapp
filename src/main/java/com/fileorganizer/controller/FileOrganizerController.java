package com.fileorganizer.controller;

import java.util.HashMap;
import java.util.Map;

import com.fileorganizer.service.FileOrganizerService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

@Controller
public class FileOrganizerController {

    private final FileOrganizerService fileOrganizerService;

    public FileOrganizerController(FileOrganizerService fileOrganizerService) {
        this.fileOrganizerService = fileOrganizerService;
    }

    @GetMapping("/")
    public String showHomePage() {
        return "index";
    }

    @PostMapping("/organize")
    public String organizeFiles(@RequestParam String folderPath,
                                @RequestParam Map<String,String> allParams,
                                Model model) {
        try {
            // Extract only folderNames[...] params and strip the prefix
            Map<String,String> folderNames = new HashMap<>();

            allParams.forEach((key, value) -> {
                if (key.startsWith("folderNames[")) {
                    // key looks like folderNames[pdf]
                    int start = key.indexOf('[') + 1;
                    int end = key.indexOf(']', start);
                    if (end > start) {
                        String ext = key.substring(start, end).toLowerCase();
                        folderNames.put(ext, value);
                    }
                }
            });

            fileOrganizerService.organizeFiles(folderPath, folderNames);
            model.addAttribute("message", "Files organized successfully!");
            return "index";
        } catch (Exception e) {
            model.addAttribute("error", "Error: " + e.getMessage());
            return "index";
        }
    }
}