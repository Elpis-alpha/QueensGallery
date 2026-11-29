package com.queensgallery.lambda

import com.amazonaws.serverless.proxy.model.AwsProxyRequest
import com.amazonaws.serverless.proxy.model.AwsProxyResponse
import com.amazonaws.serverless.proxy.model.HttpApiV2ProxyRequest
import com.amazonaws.serverless.proxy.spring.SpringBootLambdaContainerHandler
import com.amazonaws.services.lambda.runtime.Context
import com.amazonaws.services.lambda.runtime.RequestStreamHandler
import com.queensgallery.QueensgalleryApplication
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream

/**
 * AWS Lambda entry point. Routes both:
 *   - API Gateway HTTP API + Lambda Function URL (v2 / HttpApiV2ProxyRequest)
 *   - API Gateway REST (v1 / AwsProxyRequest)
 *
 * Each handler starts its own Spring context, so v1 is lazy: it only starts one if a REST event
 * actually arrives. A function behind a Function URL or HTTP API boots Spring once.
 */
class LambdaHandler : RequestStreamHandler {

    override fun handleRequest(inputStream: InputStream, outputStream: OutputStream, context: Context) {
        val raw = inputStream.readBytes()
        val requestBody = JSONObject(String(raw))

        if (requestBody.optString("version") == "2.0") {
            // Strip the `/api` stage prefix an API Gateway HTTP API setup adds; harmless for Function URL.
            if (requestBody.has("rawPath")) {
                requestBody.put("rawPath", requestBody.optString("rawPath").removePrefix("/api"))
            }
            v2Handler.proxyStream(
                ByteArrayInputStream(requestBody.toString().toByteArray()),
                outputStream,
                context,
            )
        } else {
            v1Handler.proxyStream(ByteArrayInputStream(raw), outputStream, context)
        }
    }

    companion object {
        private val v2Handler: SpringBootLambdaContainerHandler<HttpApiV2ProxyRequest, AwsProxyResponse> =
            SpringBootLambdaContainerHandler.getHttpApiV2ProxyHandler(QueensgalleryApplication::class.java)

        private val v1Handler: SpringBootLambdaContainerHandler<AwsProxyRequest, AwsProxyResponse> by lazy {
            SpringBootLambdaContainerHandler.getAwsProxyHandler(QueensgalleryApplication::class.java)
        }
    }
}
