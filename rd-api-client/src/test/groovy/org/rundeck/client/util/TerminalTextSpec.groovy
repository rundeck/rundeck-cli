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

package org.rundeck.client.util

import spock.lang.Specification
import spock.lang.Unroll

class TerminalTextSpec extends Specification {
    @Unroll
    def "sanitize #label"() {
        expect:
            TerminalText.sanitize(input) == expected
        where:
            label              | input                         | expected
            "null"             | null                          | null
            "empty"            | ""                            | ""
            "plain"            | "job name"                    | "job name"
            "keeps whitespace" | "a\tb\nc\rd"                  | "a\tb\nc\rd"
            "strips esc"       | "a\u001bb"                    | "ab"
            "strips osc"       | "pre\u001b]0;owned\u0007post" | "pre]0;ownedpost"
            "strips c1"        | "a\u009b31m"                  | "a31m"
            "keeps markup"     | "name @|red x|@ end"          | "name @|red x|@ end"
    }

    def "sanitize keeps controls when raw"() {
        given:
            TerminalText.setRaw(true)
        expect:
            TerminalText.sanitize("a\u001b[31mX") == "a\u001b[31mX"
            TerminalText.sanitize("pre\u001b]0;owned\u0007post") == "pre\u001b]0;owned\u0007post"
        cleanup:
            TerminalText.setRaw(false)
    }
}
