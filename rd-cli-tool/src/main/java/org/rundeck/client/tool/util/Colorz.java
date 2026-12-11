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

package org.rundeck.client.tool.util;


import org.rundeck.client.tool.format.AnsiPlain;
import org.rundeck.client.tool.format.Preformatted;
import org.rundeck.client.util.TerminalText;

import java.util.LinkedHashMap;
import java.util.Map;

public class Colorz {
    /**
     * Return a map with key/values replaced with colorized versions, if specified
     *
     * @param data data
     * @param colors  key color, or null
     *
     * @return colorized keys/values
     */
    public static Map<?, ?> colorizeMapRecurse(
            Map<?, ?> data,
            String... colors
    )
    {
        LinkedHashMap<Object, Object> result = new LinkedHashMap<>();
        data.keySet().forEach(k -> {
            final Object value = data.get(k);
            String keyColor = colors != null && colors.length > 0 ? colors[0] : null;
            String[] subcolors = null;
            if (colors != null && colors.length > 1) {
                subcolors = new String[colors.length - 1];
                System.arraycopy(colors, 1, subcolors, 0, subcolors.length);
            }
            Object renderedKey = keyColor != null
                    ? new Preformatted(AnsiPlain.colorize(keyColor, TerminalText.sanitize(String.valueOf(k))))
                    : k instanceof String ? TerminalText.sanitize((String) k) : k;
            Object renderedValue;
            if (value instanceof Map && subcolors != null) {
                renderedValue = colorizeMapRecurse((Map) value, subcolors);
            } else if (value instanceof String) {
                renderedValue = TerminalText.sanitize((String) value);
            } else {
                renderedValue = value;
            }
            result.put(renderedKey, renderedValue);
        });
        return result;
    }
}
