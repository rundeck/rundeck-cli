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

package org.rundeck.client.api.model

import spock.lang.Specification

class ServerDisplaySpec extends Specification {
    def "job, project, user and key names drop controls and keep picocli text"() {
        given:
            def payload = "good\u001b]0;x\u0007 @|red bad|@"

        expect:
            new JobItem(id: "id\u001b", group: "grp", name: payload).toBasicString() ==
                    "id\u001b grp/good]0;x @|red bad|@"
            new ProjectItem(name: payload, description: "desc\u001b").toBasicString() ==
                    "good]0;x @|red bad|@: desc"
            new User(login: payload, firstName: "A\u0000", lastName: "B", email: "a@b.c").toBasicString() ==
                    "good]0;x @|red bad|@: name [A], last Name [B], email [a@b.c]"
            new KeyStorageItem(path: "keys/" + payload, type: KeyStorageItem.KeyItemType.file).toBasicString()
                    .startsWith("keys/good]0;x @|red bad|@")
    }

    def "error text is sanitized for display"() {
        given:
            def response = new ErrorResponse()
            response.messageString = "failed \u001b]52;c;e\u0007 @|red no|@"
            def deleted = new DeleteJob()
            deleted.id = "1"
            deleted.message = "nope\u001b"
            def loaded = new JobLoadItem()
            loaded.id = "1"
            loaded.name = "job\u001b"
            loaded.error = "bad @|red x|@\u0007"

        expect:
            response.toString().contains("failed ]52;c;e @|red no|@")
            !response.toString().contains("\u001b")
            deleted.toBasicString() == "[1] nope"
            loaded.toBasicString() == "[1] job\n\t:bad @|red x|@"
    }
}
