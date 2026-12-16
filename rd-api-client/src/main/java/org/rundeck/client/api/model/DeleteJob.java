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
import org.rundeck.client.util.TerminalText;


@JsonIgnoreProperties(ignoreUnknown = true)
public class DeleteJob {
    private String error;
    private String message;
    private String id;
    private String errorCode;

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String toBasicString() {
        if (null != getErrorCode()) {
            return String.format(
                    "[%s] (%s) %s",
                    getId(),
                    getErrorCode(),
                    getError() != null ? TerminalText.sanitize(getError()) : ""
            );
        } else if (null != getMessage()) {
            return String.format("[%s] %s", getId(), TerminalText.sanitize(getMessage()));
        } else {
            return String.format("[%s]", getId());
        }
    }
}
