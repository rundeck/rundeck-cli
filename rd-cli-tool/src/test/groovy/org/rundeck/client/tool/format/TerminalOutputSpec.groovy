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

package org.rundeck.client.tool.format

import org.rundeck.client.util.ModelMap
import picocli.CommandLine
import spock.lang.Specification

class TerminalOutputSpec extends Specification {
    def "colorize does not parse markup inside the text"() {
        given:
            def payload = "name @|red owned|@ end"

        expect:
            AnsiPlain.colorize(CommandLine.Help.Ansi.OFF, "green", payload) == payload
            AnsiPlain.colorize(CommandLine.Help.Ansi.ON, "green", payload).contains(payload)
            AnsiPlain.colorize(CommandLine.Help.Ansi.ON, "green", payload).contains("\u001B[")
    }

    def "nice formatter sanitizes map and list values but not a raw log line"() {
        given:
            def formatter = new NiceFormatter(new ToStringFormatter())
            def logLine = "log \u001b[31mred\u001b[0m"

        expect:
            formatter.format(logLine) == logLine
            formatter.format([name: "a\u001b]0;x\u0007", note: "@|red n|@"]).contains("a]0;x")
            formatter.format([name: "a\u001b]0;x\u0007", note: "@|red n|@"]).contains("@|red n|@")
            !formatter.format([log: "a\u001b[31mred"]).contains("\u001b")
            formatter.format(new ModelMap([log: "a\u001b[31mred"])).contains("a\u001b[31mred")
            !formatter.format([id: "abc\u001b"]).contains("abc\u001b")
            formatter.format(new ModelMap([id: "abc\u001b"])).contains("abc\u001b")
            formatter.format(["already \u001b"]).contains("already ")
            !formatter.format(["already \u001b"]).contains("\u001b")
            formatter.format([new Preformatted("keep \u001b")]).contains("keep \u001b")
            !formatter.format([errors: ["bad\u001b"]]).contains("\u001b")
    }

    def "preformatted values keep cli color codes"() {
        given:
            def formatter = new NiceFormatter(new ToStringFormatter())
            def colored = new Preformatted("key\u001b[33m")

        expect:
            formatter.format([(colored): "v\u001b"]).contains("key\u001b[33m")
            formatter.format([(colored): "v\u001b"]).contains("v")
            !formatter.format([(colored): "v\u001b"]).contains("v\u001b")
    }

    def "yaml and json write preformatted keys as text"() {
        given:
            def plain = [(new Preformatted("policy-name")): "bad name"]
            def colored = [(new Preformatted("policy\u001b[33m")): "bad name"]

        expect:
            new YamlFormatter().format(plain).contains("policy-name")
            new JsonFormatter().format(plain).contains("policy-name")
            !new YamlFormatter().format(colored).contains("Preformatted")
            new JsonFormatter().format(colored).contains("policy")
    }
}
