package com.blooddonation.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple blood group compatibility helper.
 */
public final class BloodCompatibilityUtil {

    private static final Map<String, List<String>> COMPATIBILITY = new LinkedHashMap<>();

    static {
        COMPATIBILITY.put("O-", Arrays.asList("O-"));
        COMPATIBILITY.put("O+", Arrays.asList("O-", "O+"));
        COMPATIBILITY.put("A-", Arrays.asList("O-", "A-"));
        COMPATIBILITY.put("A+", Arrays.asList("O-", "O+", "A-", "A+"));
        COMPATIBILITY.put("B-", Arrays.asList("O-", "B-"));
        COMPATIBILITY.put("B+", Arrays.asList("O-", "O+", "B-", "B+"));
        COMPATIBILITY.put("AB-", Arrays.asList("O-", "A-", "B-", "AB-"));
        COMPATIBILITY.put("AB+", Arrays.asList("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"));
    }

    private BloodCompatibilityUtil() {
    }

    public static List<String> compatibleDonorGroups(String recipientGroup) {
        List<String> groups = COMPATIBILITY.get(recipientGroup);
        return groups == null ? Collections.<String>emptyList() : groups;
    }

    public static boolean isCompatible(String donorGroup, String recipientGroup) {
        return compatibleDonorGroups(recipientGroup).contains(donorGroup);
    }
}