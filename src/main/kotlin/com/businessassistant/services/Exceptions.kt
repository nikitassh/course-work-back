package com.businessassistant.services

class UnauthorizedException(message: String = "Unauthorized") : Exception(message)
class ForbiddenException(message: String = "Forbidden") : Exception(message)
class NotFoundException(message: String = "Not found") : Exception(message)
class ValidationException(message: String) : Exception(message)
class EmailAlreadyExistsException(message: String = "Email already exists") : Exception(message)
class AiServiceException(message: String = "AI service error") : Exception(message)
