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

package org.rundeck.client.tool.format;

import picocli.CommandLine;

/**
 * Applies a picocli color style around text without parsing that text as markup.
 */
public final class AnsiPlain {
    private AnsiPlain() {
    }

    public static String colorize(String color, String text) {
        return colorize(CommandLine.Help.Ansi.AUTO, color, text);
    }

    public static String colorize(CommandLine.Help.Ansi ansi, String color, String text) {
        if (text == null || color == null) {
            return text;
        }
        String token = "\uE000";
        while (text.contains(token)) {
            token = token + "\uE000";
        }
        String rendered = ansi.string("@|" + color + " " + token + "|@");
        int at = rendered.indexOf(token);
        if (at < 0) {
            return text;
        }
        return rendered.substring(0, at) + text + rendered.substring(at + token.length());
    }
}
