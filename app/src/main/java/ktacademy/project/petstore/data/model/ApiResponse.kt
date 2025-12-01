package ktacademy.project.petstore.data.model

import okhttp3.Headers
import okhttp3.ResponseBody

sealed class ApiResponse<out T> {
    data class Success<out T>(val data: T) : ApiResponse<T>()
    data class Error(val code: Int, val message: String?) : ApiResponse<Nothing>()
}

//data class ApiResponse <T>(
//    val data: T? = null,
//    val code: Int = 0,
//    val body: Any? = null,
//    val errorBody: ResponseBody? = null,
//    val headers: Headers?,
//    val isSuccess: Boolean = false
//)