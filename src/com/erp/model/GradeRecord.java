package com.erp.model;

/**
 * Java 21 Record for immutable grade representation.
 * Automatically generates getters, equals, hashCode, and toString.
 */
public record GradeRecord(String courseCode, String courseName, double score) {
    public GradeRecord {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100");
        }
    }
}