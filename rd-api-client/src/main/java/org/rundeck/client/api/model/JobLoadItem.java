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

package org.rundeck.client.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.rundeck.client.util.ModelMap;
import org.rundeck.client.util.TerminalText;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class JobLoadItem extends JobItem {

    @Getter @Setter private String error;
    @Getter @Setter private Integer index;

    @Override
    public String toBasicString() {
        if (null != error) {
            return String.format(
                    "[%s] %s%s\n\t:%s",
                    getId() != null ? getId() : "id:?",
                    getGroup() != null ? TerminalText.sanitize(getGroup()) + "/" : "",
                    getName() != null ? TerminalText.sanitize(getName()) : "(missing name)",
                    TerminalText.sanitize(getError())
            );
        } else {
            return super.toBasicString();
        }
    }

    @Override
    public Map<?, ?> asMap() {
        ModelMap<Object, Object> map = new ModelMap<>(toMap());
        if (null != error) {
            map.put("error", getError());
        }
        return map;
    }
}
