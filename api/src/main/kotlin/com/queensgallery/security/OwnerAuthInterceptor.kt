package com.queensgallery.security

import com.queensgallery.exception.AccessNotAllowedException
import com.queensgallery.exception.UnauthorizedAccessException
import com.queensgallery.service.AdminAuthService
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.method.HandlerMethod
import org.springframework.web.servlet.HandlerInterceptor

/**
 * Reads the owner's session token on every request. A valid one becomes [CurrentAdmin] on the request
 * (public routes use it too, e.g. to show the owner hidden products). [OwnerOnly] routes refuse without it.
 * Exceptions thrown here go through GlobalExceptionHandler like any other: HTTP 200 with 107.
 */
@Component
class OwnerAuthInterceptor(private val adminAuthService: AdminAuthService) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        val token = request.getHeader("Authorization")
            ?.takeIf { it.startsWith("Bearer ", ignoreCase = true) }
            ?.substring(7)?.trim()?.ifEmpty { null }
        val admin = token?.let { adminAuthService.authenticate(it) }
        if (admin != null) request.setAttribute(CurrentAdmin.ATTRIBUTE, admin)

        val ownerOnly = (handler as? HandlerMethod)?.getMethodAnnotation(OwnerOnly::class.java) ?: return true
        if (admin == null) throw UnauthorizedAccessException("Please sign in again.")
        if (admin.mustChangePassword && !ownerOnly.allowTemporaryPassword) {
            throw AccessNotAllowedException("Change your temporary password first.")
        }
        return true
    }
}
