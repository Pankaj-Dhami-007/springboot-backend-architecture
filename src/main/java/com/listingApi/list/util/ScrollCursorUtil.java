
package com.listingApi.list.util;

import org.springframework.data.domain.KeysetScrollPosition;
import org.springframework.data.domain.ScrollPosition;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Base64;
import java.util.Map;

public final class ScrollCursorUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private ScrollCursorUtil() {}

    // Encode ScrollPosition → Base64 cursor
    public static String encode(ScrollPosition position) {

        if (position == null || position.isInitial()) {
            return null;
        }

        if (position instanceof KeysetScrollPosition keyset) {

            try {

                String json = objectMapper.writeValueAsString(keyset.getKeys());

                return Base64.getUrlEncoder()
                        .encodeToString(json.getBytes());

            } catch (Exception e) {

                throw new RuntimeException("Failed to encode scroll cursor", e);

            }
        }

        return null;
    }

    // Decode Base64 cursor → ScrollPosition
    public static ScrollPosition decode(String cursor) {

        if (cursor == null || cursor.isBlank()) {
            return ScrollPosition.keyset();
        }

        try {

            String json = new String(Base64.getUrlDecoder().decode(cursor));

            Map<String, Object> keys =
                    objectMapper.readValue(json, new TypeReference<>() {});

            return ScrollPosition.forward(keys);

        } catch (Exception e) {

            return ScrollPosition.keyset();
        }
    }
}

//public final class ScrollCursorUtil {
//
//    private ScrollCursorUtil() {
//        // prevent instantiation
//    }
//
//    public static String encode(ScrollPosition position) {
//
//        if (position == null || position.isInitial()) {
//            return null;
//        }
//
//        if (position instanceof KeysetScrollPosition keyset) {
//
//            Map<String, Object> keys = keyset.getKeys();
//
//            StringBuilder sb = new StringBuilder();
//
//            keys.forEach((k, v) -> {
//                if (sb.length() > 0) sb.append(",");
//                sb.append(k).append("=").append(v);
//            });
//
//            return Base64.getEncoder()
//                    .encodeToString(sb.toString().getBytes());
//        }
//
//        return null;
//    }
//
//    public static ScrollPosition decode(String scrollId) {
//
//        if (scrollId == null || scrollId.isBlank()) {
//            return ScrollPosition.keyset();
//        }
//
//        try {
//
//            String decoded =
//                    new String(Base64.getDecoder().decode(scrollId));
//
//            Map<String, Object> keys = new HashMap<>();
//
//            for (String pair : decoded.split(",")) {
//
//                String[] kv = pair.split("=");
//
//                if (kv.length == 2) {
//
//                    try {
//                        keys.put(kv[0], Long.parseLong(kv[1]));
//                    } catch (NumberFormatException e) {
//                        keys.put(kv[0], kv[1]);
//                    }
//
//                }
//            }
//
//            return ScrollPosition.forward(keys);
//
//        } catch (Exception e) {
//
//            return ScrollPosition.keyset();
//
//        }
//    }
//}