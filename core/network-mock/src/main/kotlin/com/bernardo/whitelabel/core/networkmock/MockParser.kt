package com.bernardo.whitelabel.core.networkmock

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.flatMap
import com.bernardo.whitelabel.core.common.result.mapError
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** Parses and validates one mock file. Errors are returned as readable reasons, never thrown. */
internal class MockParser(private val json: Json = Json { ignoreUnknownKeys = false }) {

    fun parse(path: String, content: String): DataResult<LoadedMock, String> = parseObject(content)
        .flatMap(::decodeDefinition)
        .flatMap { definition ->
            val errors = validate(definition)
            if (errors.isEmpty()) {
                DataResult.Success(LoadedMock(path = path, definition = definition))
            } else {
                DataResult.Failure(errors.joinToString("; "))
            }
        }
        .mapError { reason -> "Mock file $reason" }

    private fun parseObject(content: String): DataResult<JsonObject, String> = try {
        when (val root = json.parseToJsonElement(content)) {
            is JsonObject -> DataResult.Success(root)
            else -> DataResult.Failure("must be a JSON object")
        }
    } catch (exception: SerializationException) {
        DataResult.Failure("is not valid JSON: ${exception.message}")
    }

    private fun decodeDefinition(root: JsonObject): DataResult<MockDefinition, String> = try {
        DataResult.Success(json.decodeFromJsonElement(deserializer = MockDefinition.serializer(), element = root))
    } catch (exception: IllegalArgumentException) {
        // SerializationException is an IllegalArgumentException too.
        DataResult.Failure("is not a valid mock: ${exception.message}")
    }

    private fun validate(definition: MockDefinition): List<String> = buildList {
        val response = definition.response

        if (HTTP_METHODS.none { it.equals(other = definition.method, ignoreCase = true) }) {
            add(""""method" ${definition.method} is not one of ${HTTP_METHODS.joinToString()}""")
        }
        if (!isFullUrl(definition.url)) add(""""url" must be a full URL starting with http:// or https://""")
        if (definition.url.split('/').any(::hasPartialPlaceholder)) {
            add(""""url" may only use braces for a whole segment, such as /{id}""")
        }
        if (definition.failure == null && response == null) {
            add(""""response" is required unless "failure" is set""")
        }
        if (response != null) {
            if (response.statusCode !in STATUS_CODES) {
                add(""""response.statusCode" must be between ${STATUS_CODES.first} and ${STATUS_CODES.last}""")
            }
            if (response.delayMillis < 0) add(""""response.delayMillis" must not be negative""")
        }
    }

    private fun hasPartialPlaceholder(segment: String): Boolean =
        segment.any { it == '{' || it == '}' } && !isUrlPlaceholder(segment)

    private fun isFullUrl(url: String): Boolean =
        listOf("http://", "https://").any { url.startsWith(prefix = it, ignoreCase = true) }

    companion object {
        /** HTTP verbs a mock may use. Same list as the network contract; this module does not depend on it. */
        val HTTP_METHODS = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")

        /** The status codes a mock response may use. */
        private val STATUS_CODES = 100..599
    }
}
