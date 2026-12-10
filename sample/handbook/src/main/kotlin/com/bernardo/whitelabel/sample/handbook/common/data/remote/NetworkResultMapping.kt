package com.bernardo.whitelabel.sample.handbook.common.data.remote

import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.sample.handbook.common.domain.DataError

private const val HTTP_NOT_FOUND = 404

internal fun NetworkResult.Failure.toDataError(): DataError = when (this) {
    is NetworkResult.Failure.Http ->
        if (statusCode == HTTP_NOT_FOUND) DataError.NotFound else DataError.Unexpected

    is NetworkResult.Failure.Timeout, is NetworkResult.Failure.Generic -> DataError.Network

    is NetworkResult.Failure.Serialization -> DataError.Unexpected
}
