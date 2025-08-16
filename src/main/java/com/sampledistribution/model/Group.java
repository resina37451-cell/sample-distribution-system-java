package com.sampledistribution.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents a group of samples with a name and list of sample numbers
 */
public class Group {
    private String name;
    private List<Integer> samples;

    public Group() {}

    public Group(String name, List<Integer> samples) {
        this.name = name;
        this.samples = samples;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Integer> getSamples() {
        return samples;
    }

    public void setSamples(List<Integer> samples) {
        this.samples = samples;
    }

    public int getSize() {
        return samples != null ? samples.size() : 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Group group = (Group) o;
        return Objects.equals(name, group.name) && Objects.equals(samples, group.samples);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, samples);
    }

    @Override
    public String toString() {
        return "Group{" +
                "name='" + name + '\'' +
                ", samples=" + samples +
                '}';
    }
}