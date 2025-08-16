package com.sampledistribution.service;

import com.sampledistribution.model.Group;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Service containing the core sample distribution logic
 * Converted from Python functions in app.py
 */
@Service
public class SampleDistributionService {

    /**
     * Divide samples randomly into specified number of groups
     * Equivalent to Python function: divide_samples(samples, num_groups)
     */
    public List<List<Integer>> divideSamples(List<Integer> samples, int numGroups) {
        // Create a copy to avoid modifying the original list
        List<Integer> shuffledSamples = new ArrayList<>(samples);
        Collections.shuffle(shuffledSamples);
        
        List<List<Integer>> groups = new ArrayList<>();
        
        // Initialize groups
        for (int i = 0; i < numGroups; i++) {
            groups.add(new ArrayList<>());
        }
        
        // Distribute samples using round-robin approach
        for (int i = 0; i < shuffledSamples.size(); i++) {
            groups.get(i % numGroups).add(shuffledSamples.get(i));
        }
        
        // Sort each group for consistent output
        groups.forEach(Collections::sort);
        
        return groups;
    }

    /**
     * Redistribute existing groups by splitting each into two subgroups
     * Equivalent to Python function: redistribute_groups(groups, var1_name, var2_name)
     */
    public List<Group> redistributeGroups(List<Group> currentGroups, String var1Name, String var2Name) {
        List<Group> newGroups = new ArrayList<>();
        
        for (Group group : currentGroups) {
            // Split each group into two subgroups
            List<List<Integer>> subgroups = divideSamples(group.getSamples(), 2);
            
            // Create new groups with appropriate names
            String baseName = group.getName();
            newGroups.add(new Group(baseName + " - " + var1Name, subgroups.get(0)));
            newGroups.add(new Group(baseName + " - " + var2Name, subgroups.get(1)));
        }
        
        return newGroups;
    }

    /**
     * Initialize experiment with total samples and group configuration
     */
    public List<Group> initializeExperiment(int totalSamples, List<String> groupNames) {
        // Create sample list from 1 to totalSamples
        List<Integer> samples = IntStream.rangeClosed(1, totalSamples)
                .boxed()
                .collect(Collectors.toList());
        
        // Divide samples into groups
        List<List<Integer>> dividedSamples = divideSamples(samples, groupNames.size());
        
        // Create Group objects
        List<Group> groups = new ArrayList<>();
        for (int i = 0; i < groupNames.size(); i++) {
            groups.add(new Group(groupNames.get(i), dividedSamples.get(i)));
        }
        
        return groups;
    }

    /**
     * Generate export text for current distribution
     */
    public String generateExportText(List<Group> groups, int stage) {
        StringBuilder exportText = new StringBuilder();
        exportText.append("Sample Distribution - Stage ").append(stage).append("\n");
        exportText.append("=".repeat(40)).append("\n\n");
        
        for (Group group : groups) {
            exportText.append(group.getName()).append(": ").append(group.getSamples()).append("\n");
        }
        
        return exportText.toString();
    }

    /**
     * Validate initialization parameters
     */
    public List<String> validateInitialization(int totalSamples, int numGroups) {
        List<String> errors = new ArrayList<>();
        
        if (totalSamples <= 0) {
            errors.add("Total samples must be greater than 0");
        }
        
        if (numGroups <= 0) {
            errors.add("Number of groups must be greater than 0");
        }
        
        if (numGroups > totalSamples) {
            errors.add("Number of groups must not exceed total samples");
        }
        
        return errors;
    }

    /**
     * Generate default group names if not provided
     */
    public List<String> generateDefaultGroupNames(int numGroups, Map<String, String> providedNames) {
        List<String> groupNames = new ArrayList<>();
        
        for (int i = 0; i < numGroups; i++) {
            String providedName = providedNames.get("group_name_" + i);
            if (providedName != null && !providedName.trim().isEmpty()) {
                groupNames.add(providedName.trim());
            } else {
                groupNames.add("Group " + (i + 1));
            }
        }
        
        return groupNames;
    }

    /**
     * Generate default variable names for redistribution
     */
    public String[] generateDefaultVariableNames(String var1Name, String var2Name, int currentStage) {
        String finalVar1 = (var1Name != null && !var1Name.trim().isEmpty()) 
            ? var1Name.trim() 
            : "Var1_Stage" + (currentStage + 1);
            
        String finalVar2 = (var2Name != null && !var2Name.trim().isEmpty()) 
            ? var2Name.trim() 
            : "Var2_Stage" + (currentStage + 1);
            
        return new String[]{finalVar1, finalVar2};
    }
}