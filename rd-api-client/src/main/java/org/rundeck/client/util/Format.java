/*
 * Copyright 2017 Rundeck, Inc. (http://rundeck.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.rundeck.client.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Formatting utilities
 */
public class Format {
    private Format() {
    }

    public static String format(String format, DataOutput data, final String start, final String end) {
        return format(format, data.asMap(), start, end);
    }

    public static String format(String format, Map<?, ?> data, final String start, final String end) {
        Pattern pat = Pattern.compile(Pattern.quote(start) + "([\\w._-]+)" + Pattern.quote(end));
        Matcher matcher = pat.matcher(format);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String found = matcher.group(1);
            String[] path = new String[]{found};
            if (found.contains(".")) {
                path = found.split("\\.");
            }
            Object result = descend(data, path);
            String replacement = "";
            if (result != null) {
                String text = result.toString();
                if (shouldSanitize(data, path)) {
                    text = TerminalText.sanitize(text);
                }
                replacement = Matcher.quoteReplacement(text);
            }
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);

        return sb.toString();
    }

    /**
     * Execution log text, ids, status and error codes stay raw only on a {@link ModelMap}.
     * The same key on a plain map, such as a node attribute, is sanitized.
     */
    private static boolean shouldSanitize(final Map<?, ?> root, final String[] path) {
        if (path.length == 0) {
            return false;
        }
        String leaf = path[path.length - 1];
        Map<?, ?> holder = mapHolding(root, path);
        if (!(holder instanceof ModelMap)) {
            return true;
        }
        return !"log".equals(leaf) && !TerminalText.isServerGeneratedField(leaf);
    }

    /**
     * The map that directly contains the leaf of the path.
     */
    private static Map<?, ?> mapHolding(final Map<?, ?> root, final String[] path) {
        Map<?, ?> current = root;
        for (int i = 0; i < path.length - 1; i++) {
            Object next = current == null ? null : current.get(path[i]);
            if (!(next instanceof Map)) {
                return null;
            }
            current = (Map<?, ?>) next;
        }
        return current;
    }

    private static Object descend(final Map<?, ?> data, final String... found) {
        if (found == null || found.length == 0) {
            return null;
        }
        String key = found[0];

        Object value = data.getOrDefault(key, null);
        if (null == value) {
            return null;
        }
        if (found.length > 1) {
            String[] rest = new String[found.length - 1];
            System.arraycopy(found, 1, rest, 0, rest.length);
            if (value instanceof Map) {
                return descend((Map) value, rest);
            } else {
                return null;
            }
        } else {
            return value;
        }
    }

    public static Function<Map<?, ?>, String> formatter(String format, final String start, final String end) {
        return (Map<?, ?> map) -> format(format, map, start, end);
    }

    public static <X extends DataOutput> Function<X, String> dataFormatter(
            String format,
            final String start,
            final String end
    )
    {
        return formatter(format, DataOutput::asMap, start, end);
    }

    @SuppressWarnings("SameParameterValue")
    public static <X> Function<X, String> formatter(
            String format,
            Function<X, Map<?, ?>> convert,
            final String start,
            final String end
    )
    {
        return (X obj) -> format(format, convert.apply(obj), start, end);
    }

    public static String date(Date date, String simpleFormat) {
        return new SimpleDateFormat(simpleFormat).format(date);
    }

}
