package com.gio.secureops.error;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.gio.secureops.membership.DuplicateMembershipException;
import com.gio.secureops.membership.DuplicateOrganizationNameException;
import com.gio.secureops.membership.DuplicateUserEmailException;
import com.gio.secureops.membership.MembershipNotFoundException;
import com.gio.secureops.membership.OrganizationNotFoundException;
import com.gio.secureops.membership.UserNotFoundException;
import com.gio.secureops.order.OrderNotFoundException;
import com.gio.secureops.product.CategoryInUseException;
import com.gio.secureops.product.CategoryNotFoundException;
import com.gio.secureops.product.DuplicateCategoryNameException;
import com.gio.secureops.product.InsufficientStockException;
import com.gio.secureops.product.InvalidFileUploadException;
import com.gio.secureops.product.ProductImageNotFoundException;
import com.gio.secureops.product.ProductNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = 
        LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
        HttpStatus status,
        String message,
        HttpServletRequest request,
        List<FieldValidationError> fieldErrors
    ) {
        ApiErrorResponse response = new ApiErrorResponse(
            Instant.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            request.getRequestURI(),
            fieldErrors
        );

        return ResponseEntity.status(status).body(response);
    }

    private ResponseEntity<ApiErrorResponse> buildErrorResponse(
        HttpStatus status,
        String message,
        HttpServletRequest request
    ) {
        return buildErrorResponse(status, message, request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(
        MethodArgumentNotValidException ex,
        HttpServletRequest request
    ) {
        List<FieldValidationError> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(fieldError -> new FieldValidationError(
                fieldError.getField(),
                fieldError.getDefaultMessage()
            ))
            .toList();

        HttpStatus status = HttpStatus.BAD_REQUEST;

        return buildErrorResponse(
            status,
            "Validation failed",
            request,
            fieldErrors
        );
    }
    
    @ExceptionHandler()
    public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadable(
        HttpMessageNotReadableException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST,
             "Invalid request body", request);
    }
    
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiErrorResponse> handleOptimisticLockingFailure(
        ObjectOptimisticLockingFailureException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.CONFLICT,
            "The product was updated by another request. Please try again",
            request
        );
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleProductNotFoundException(
        ProductNotFoundException ex,
        HttpServletRequest request
    ) {

        return buildErrorResponse(
            HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleCategoryNotFoundException(
        CategoryNotFoundException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateCategoryNameException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateCategoryNameException(
        DuplicateCategoryNameException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(CategoryInUseException.class)
    public ResponseEntity<ApiErrorResponse> handleCategoryInUseException(
        CategoryInUseException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderNotFoundException(
        OrderNotFoundException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiErrorResponse> handleInsufficentStockException(
        InsufficientStockException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateUserEmailException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateUserEmailException(
        DuplicateUserEmailException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateOrganizationNameException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateOrganizationNameException(
        DuplicateOrganizationNameException ex,
        HttpServletRequest request
    ) {
            return buildErrorResponse(
            HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateMembershipException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateMembershipException(
        DuplicateMembershipException ex,
        HttpServletRequest request
    ) {
            return buildErrorResponse(
            HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleUserNotFoundException(
        UserNotFoundException ex,
        HttpServletRequest request
    ) {
            return buildErrorResponse(
            HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(OrganizationNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleOrganizationNotFoundException(
        OrganizationNotFoundException ex,
        HttpServletRequest request
    ) {
            return buildErrorResponse(
            HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(MembershipNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleMembershipNotFoundException(
        MembershipNotFoundException ex,
        HttpServletRequest request
    ) {
            return buildErrorResponse(
            HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidFileUploadException.class)
    public ResponseEntity<ApiErrorResponse> handleMembershipNotFoundException(
        InvalidFileUploadException ex,
        HttpServletRequest request
    ) {
            return buildErrorResponse(
            HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(ProductImageNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleMembershipNotFoundException(
        ProductImageNotFoundException ex,
        HttpServletRequest request
    ) {
            return buildErrorResponse(
            HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidFileUploadException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidFileUpload(
        InvalidFileUploadException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(ProductImageNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleProductImageNotFound(
        ProductImageNotFoundException ex,
        HttpServletRequest request
    ) {
        return buildErrorResponse(
            HttpStatus.NOT_FOUND,
            ex.getMessage(),
            request
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
        Exception ex,
        HttpServletRequest request
    ) {
        log.error("Unexpected exception while handling request: method={}, path={}",
            request.getMethod(),
            request.getRequestURI(),
            ex
        );

        return buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occured",
            request
        );
    }
}
