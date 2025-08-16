package com.sampledistribution.controller;

import com.sampledistribution.model.ExperimentSession;
import com.sampledistribution.model.Group;
import com.sampledistribution.service.SampleDistributionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Main controller for the Sample Distribution System
 * Converted from Flask routes in app.py
 */
@Controller
public class SampleController {

    private static final String SESSION_KEY = "experimentSession";
    private static final int MAX_STAGES = 4;

    @Autowired
    private SampleDistributionService sampleDistributionService;

    /**
     * Main page - show current state or initial form
     * Equivalent to Flask route: @app.route('/')
     */
    @GetMapping("/")
    public String index(Model model, HttpSession session, 
                       @ModelAttribute("successMessage") String successMessage,
                       @ModelAttribute("errorMessage") String errorMessage,
                       @ModelAttribute("warningMessage") String warningMessage,
                       @ModelAttribute("infoMessage") String infoMessage) {
        ExperimentSession experimentSession = getOrCreateSession(session);
        
        model.addAttribute("groups", experimentSession.getGroups());
        model.addAttribute("stage", experimentSession.getStage());
        model.addAttribute("totalSamples", experimentSession.getTotalSamples());
        
        return "index";
    }

    /**
     * Initialize the experiment with samples and initial groups
     * Equivalent to Flask route: @app.route('/initialize', methods=['POST'])
     */
    @PostMapping("/initialize")
    public String initialize(@RequestParam Map<String, String> params, 
                           HttpSession session, 
                           RedirectAttributes redirectAttributes) {
        ExperimentSession experimentSession = getOrCreateSession(session);
        
        try {
            int totalSamples = Integer.parseInt(params.getOrDefault("total_samples", "0"));
            int numGroups = Integer.parseInt(params.getOrDefault("num_groups", "0"));
            
            // Validate input
            List<String> errors = sampleDistributionService.validateInitialization(totalSamples, numGroups);
            if (!errors.isEmpty()) {
                for (String error : errors) {
                    redirectAttributes.addFlashAttribute("errorMessage", error);
                }
                return "redirect:/";
            }
            
            // Generate group names
            List<String> groupNames = sampleDistributionService.generateDefaultGroupNames(numGroups, params);
            
            // Initialize experiment
            List<Group> groups = sampleDistributionService.initializeExperiment(totalSamples, groupNames);
            
            // Update session
            experimentSession.setGroups(groups);
            experimentSession.setStage(1);
            experimentSession.setTotalSamples(totalSamples);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                String.format("Successfully initialized %d samples into %d groups", totalSamples, numGroups));
            
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid numbers for samples and groups");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error initializing experiment: " + e.getMessage());
        }
        
        return "redirect:/";
    }

    /**
     * Redistribute current groups into new subgroups
     * Equivalent to Flask route: @app.route('/redistribute', methods=['POST'])
     */
    @PostMapping("/redistribute")
    public String redistribute(@RequestParam(required = false) String var1_name,
                             @RequestParam(required = false) String var2_name,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        ExperimentSession experimentSession = getOrCreateSession(session);
        
        try {
            if (!experimentSession.hasGroups()) {
                redirectAttributes.addFlashAttribute("errorMessage", "No groups to redistribute. Please initialize first.");
                return "redirect:/";
            }
            
            int currentStage = experimentSession.getStage();
            if (currentStage >= MAX_STAGES) {
                redirectAttributes.addFlashAttribute("warningMessage", "Maximum of 4 stages reached");
                return "redirect:/";
            }
            
            // Generate variable names
            String[] varNames = sampleDistributionService.generateDefaultVariableNames(var1_name, var2_name, currentStage);
            
            // Redistribute groups
            List<Group> currentGroups = experimentSession.getGroups();
            List<Group> newGroups = sampleDistributionService.redistributeGroups(currentGroups, varNames[0], varNames[1]);
            
            // Update session
            experimentSession.setGroups(newGroups);
            experimentSession.setStage(currentStage + 1);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                String.format("Successfully redistributed into Stage %d", experimentSession.getStage()));
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error redistributing groups: " + e.getMessage());
        }
        
        return "redirect:/";
    }

    /**
     * Reset the experiment to start over
     * Equivalent to Flask route: @app.route('/reset')
     */
    @GetMapping("/reset")
    public String reset(HttpSession session, RedirectAttributes redirectAttributes) {
        ExperimentSession experimentSession = getOrCreateSession(session);
        experimentSession.reset();
        
        redirectAttributes.addFlashAttribute("infoMessage", "Experiment reset successfully");
        return "redirect:/";
    }

    /**
     * Export current group distribution as text
     * Equivalent to Flask route: @app.route('/export')
     */
    @GetMapping("/export")
    public ResponseEntity<String> export(HttpSession session, RedirectAttributes redirectAttributes) {
        ExperimentSession experimentSession = getOrCreateSession(session);
        
        if (!experimentSession.hasGroups()) {
            redirectAttributes.addFlashAttribute("errorMessage", "No groups to export");
            return ResponseEntity.badRequest().body("No groups to export");
        }
        
        List<Group> groups = experimentSession.getGroups();
        int stage = experimentSession.getStage();
        
        String exportText = sampleDistributionService.generateExportText(groups, stage);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDispositionFormData("attachment", 
            String.format("sample_distribution_stage_%d.txt", stage));
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(exportText);
    }

    /**
     * Get or create experiment session
     */
    private ExperimentSession getOrCreateSession(HttpSession session) {
        ExperimentSession experimentSession = (ExperimentSession) session.getAttribute(SESSION_KEY);
        if (experimentSession == null) {
            experimentSession = new ExperimentSession();
            session.setAttribute(SESSION_KEY, experimentSession);
        }
        return experimentSession;
    }

}