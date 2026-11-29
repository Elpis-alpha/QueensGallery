package com.queensgallery.model.response

open class BaseResponse(
    open var responseCode: String = "00",
    open var responseMessage: String = "Successful",
)

data class BaseDataResponse(var responseCode: String, var responseMessage: String, var data: Any)
