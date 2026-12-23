package edu.sst.peertutoringexchange.service;

import java.util.ArrayList;
import java.util.List;

class TagHelper {

    private TagHelper() {
    }

    static List<String> cleanTags(List<String> rawTags) {
        List<String> cleaned = new ArrayList<>();
        if (rawTags == null) {
            return cleaned;
        }
        for (String tag : rawTags) {
            if (tag != null && !tag.isBlank()) {
                cleaned.add(tag.trim());
            }
        }
        return cleaned;
    }
}
