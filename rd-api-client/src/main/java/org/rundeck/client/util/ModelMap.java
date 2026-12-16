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

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Display map built by a Rundeck model. Formatters leave {@code id}, {@code status},
 * {@code errorCode} and execution {@code log} untouched only inside this map.
 * A plain map, such as node attributes, is sanitized even when a key has one of those names.
 */
public class ModelMap<K, V> extends LinkedHashMap<K, V> {
    public ModelMap() {
    }

    public ModelMap(Map<? extends K, ? extends V> source) {
        super(source);
    }
}
