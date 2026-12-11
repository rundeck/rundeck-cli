/*
 * Copyright 2026 Rundeck, Inc. (http://rundeck.com)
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

/**
 * Prepares server-supplied text for the terminal.
 * Strips C0 and C1 control characters, keeping tab, newline and carriage return.
 * Picocli markup such as {@code @|...|@} is left intact; callers must not pass the result
 * through the picocli markup parser.
 * <p>
 * {@link #setRaw(boolean) Raw mode} skips stripping. The CLI turns it on only for {@code --raw-output}.
 */
public final class TerminalText {
    private static final InheritableThreadLocal<Boolean> RAW = new InheritableThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return Boolean.FALSE;
        }
    };

    private TerminalText() {
    }

    /**
     * When true, {@link #sanitize(String)} returns the text unchanged.
     * Control characters then reach the terminal.
     */
    public static void setRaw(boolean raw) {
        RAW.set(raw);
    }

    public static boolean isRaw() {
        return Boolean.TRUE.equals(RAW.get());
    }

    public static String sanitize(String value) {
        if (isRaw() || value == null || value.isEmpty()) {
            return value;
        }
        StringBuilder cleaned = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\t' || c == '\n' || c == '\r' || !isControl(c)) {
                cleaned.append(c);
            }
        }
        return cleaned.toString();
    }

    private static boolean isControl(char c) {
        return c <= 0x1F || (c >= 0x80 && c <= 0x9F);
    }

    /**
     * Keys Rundeck fills in on a {@link ModelMap}: job and execution ids, status, and API error codes.
     * The same key on any other map is user data and is sanitized.
     */
    public static boolean isServerGeneratedField(String key) {
        return "id".equals(key) || "status".equals(key) || "errorCode".equals(key);
    }
}
