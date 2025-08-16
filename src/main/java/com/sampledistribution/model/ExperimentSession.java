package com.sampledistribution.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the current experiment session state
 * Equivalent to Flask session data
 */
public class ExperimentSession {
    private List<Group> groups;
    private int stage;
    private int totalSamples;
    private List<String> messages;
    private List<String> messageTypes;

    public ExperimentSession() {
        this.groups = new ArrayList<>();
        this.stage = 0;
        this.totalSamples = 0;
        this.messages = new ArrayList<>();
        this.messageTypes = new ArrayList<>();
    }

    public List<Group> getGroups() {
        return groups;
    }

    public void setGroups(List<Group> groups) {
        this.groups = groups;
    }

    public int getStage() {
        return stage;
    }

    public void setStage(int stage) {
        this.stage = stage;
    }

    public int getTotalSamples() {
        return totalSamples;
    }

    public void setTotalSamples(int totalSamples) {
        this.totalSamples = totalSamples;
    }

    public List<String> getMessages() {
        return messages;
    }

    public void setMessages(List<String> messages) {
        this.messages = messages;
    }

    public List<String> getMessageTypes() {
        return messageTypes;
    }

    public void setMessageTypes(List<String> messageTypes) {
        this.messageTypes = messageTypes;
    }

    public void addMessage(String message, String type) {
        this.messages.add(message);
        this.messageTypes.add(type);
    }

    public void clearMessages() {
        this.messages.clear();
        this.messageTypes.clear();
    }

    public void reset() {
        this.groups.clear();
        this.stage = 0;
        this.totalSamples = 0;
        this.clearMessages();
    }

    public boolean hasGroups() {
        return groups != null && !groups.isEmpty();
    }

    public int getGroupCount() {
        return groups != null ? groups.size() : 0;
    }
}