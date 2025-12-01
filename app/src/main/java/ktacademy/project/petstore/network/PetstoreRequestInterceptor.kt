package ktacademy.project.petstore.network

import okhttp3.Interceptor
import okhttp3.Response

class PetstoreRequestInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val newRequest = request.newBuilder()
            .addHeader(API_KEY_HEADER_NAME, API_KEY_HEADER_VALUE)
            .addHeader(API_KEY_HEADER_TYPE_NAME, API_KEY_HEADER_TYPE_VALUE)
            .build()

        return chain.proceed(newRequest)
    }

    private companion object {
        const val API_KEY_HEADER_NAME = "api_key"
        const val API_KEY_HEADER_VALUE = "special-key"
        const val API_KEY_HEADER_TYPE_NAME = "Content-Type"
        const val API_KEY_HEADER_TYPE_VALUE = "application/json"
    }
}