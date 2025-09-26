package com.sixflags.kmp.core.api.data.api.core

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Failure
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Success
import com.sixflags.kmp.core.api.data.api.core.model.ErrorApiModel
import com.sixflags.kmp.core.environment.EnvironmentUtils
import com.sixflags.kmp.core.model.ApiException
import com.sixflags.kmp.core.model.UnauthorisedException
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.utils.EmptyContent.contentType
import io.ktor.content.TextContent
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.http.HttpStatusCode.Companion.Unauthorized
import io.ktor.http.URLBuilder
import io.ktor.http.contentType

suspend fun HttpClient.get(
    baseUrl: String = EnvironmentUtils.getBaseUrl(),
    endpoint: String,
    headers: Map<String, Any> = emptyMap(),
    queryParams: Map<String, Any> = emptyMap(),
    pathSegments: List<Any> = emptyList(),
): HttpResponse {
    val urlBuilder = URLBuilder("$baseUrl/$endpoint").apply {
        this.pathSegments += pathSegments.map { it.toString() }
    }
    return get(urlBuilder.buildString()) {
        contentType(ContentType.Application.Json)
        headers.map { (key, value) -> header(key, value) }
        queryParams.map { (key, value) -> parameter(key, value) }
    }
}

suspend fun HttpClient.post(
    baseUrl: String = EnvironmentUtils.getBaseUrl(),
    endpoint: String,
    headers: Map<String, Any> = emptyMap(),
    queryParams: Map<String, Any> = emptyMap(),
    jsonBody: String? = null,
): HttpResponse {
    return post("$baseUrl/$endpoint") {
        defaultPostRequest(headers, queryParams)
        if (jsonBody != null) {
            setBody(TextContent(jsonBody, ContentType.parse("application/json")))
        }
    }
}

suspend fun HttpClient.put(
    endpoint: String,
    headers: Map<String, Any> = emptyMap(),
    queryParams: Map<String, Any> = emptyMap(),
    jsonBody: String? = null,
): HttpResponse {
    return put("${EnvironmentUtils.getBaseUrl()}/$endpoint") {
        defaultPutRequest(headers, queryParams)
        if (jsonBody != null) {
            setBody(TextContent(jsonBody, ContentType.parse("application/json")))
        }
    }
}

private fun HttpRequestBuilder.defaultPutRequest(
    headers: Map<String, Any>,
    queryParams: Map<String, Any>,
): HttpRequestBuilder {
    return this.apply {
        contentType(ContentType.Application.Json)
        headers.map { (key, value) -> header(key, value) }
        queryParams.map { (key, value) -> parameter(key, value) }
    }
}

suspend fun HttpClient.post(
    endpoint: String,
    headers: Map<String, Any> = emptyMap(),
    queryParams: Map<String, Any> = emptyMap(),
    formDataContentBody: FormDataContent? = null,
): HttpResponse {
    return post("${EnvironmentUtils.getBaseUrl()}/$endpoint") {
        defaultPostRequest(headers, queryParams)
        if (formDataContentBody != null) {
            setBody(formDataContentBody)
        }
    }
}

suspend fun HttpClient.delete(
    endpoint: String,
    headers: Map<String, Any> = emptyMap(),
    queryParams: Map<String, Any> = emptyMap(),
    pathSegments: List<Any> = emptyList(),
): HttpResponse {
    val urlBuilder = URLBuilder("${EnvironmentUtils.getBaseUrl()}/$endpoint").apply {
        this.pathSegments += pathSegments.map { it.toString() }
    }
    return delete(urlBuilder.buildString()) {
        contentType(ContentType.Application.Json)
        headers.map { (key, value) -> header(key, value) }
        queryParams.map { (key, value) -> parameter(key, value) }
    }
}

suspend inline fun <reified T> HttpClient.execute(request: HttpClient.() -> HttpResponse): ApiResult<T> {
    return try {
        request().asResult()
    } catch (e: Exception) {
        Failure(e)
    }
}

suspend inline fun HttpClient.executeCompletable(request: HttpClient.() -> HttpResponse): ApiResult<Unit> {
    return try {
        val response = request()
        return when (response.status) {
            OK -> Success(Unit)
            else -> Failure(response.getError(), responseCode = response.status.value)
        }
    } catch (e: Exception) {
        Failure(e)
    }
}

private fun HttpRequestBuilder.defaultPostRequest(
    headers: Map<String, Any>,
    queryParams: Map<String, Any>,
): HttpRequestBuilder {
    return this.apply {
        contentType(ContentType.Application.Json)
        headers.map { (key, value) -> header(key, value) }
        queryParams.map { (key, value) -> parameter(key, value) }
    }
}

suspend inline fun <reified T> HttpResponse.asResult(): ApiResult<T> {
    return when (status) {
        OK -> Success(body())
        else -> Failure(getError(), responseCode = status.value)
    }
}

suspend inline fun HttpResponse.getError(): Throwable {
    // Attempt to grab the error message from the response, if it is available.
    val errorMessage = try {
        body<ErrorApiModel>().message
    } catch (e: NoTransformationFoundException) {
        null
    }
    val exception = if (status == Unauthorized) {
        UnauthorisedException(errorMessage)
    } else {
        ApiException(errorMessage)
    }

    return exception
}
