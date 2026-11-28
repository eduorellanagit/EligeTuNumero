package com.eligetunumero.web.common.exception;

import com.eligetunumero.web.common.exception.exceptions.EmptyFile;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.common.exception.exceptions.FileTooLarge;
import com.eligetunumero.web.common.exception.exceptions.UnsupportedFileFormat;
import com.eligetunumero.web.creditpurchase.domain.exception.CreditPurchaseAlreadyProcessed;
import com.eligetunumero.web.creditpurchase.domain.exception.InvalidCreditPlan;
import com.eligetunumero.web.creditpurchase.domain.exception.InvalidPaymentSignature;
import com.eligetunumero.web.raffle.domain.exception.*;
import com.eligetunumero.web.requests.domain.exception.*;
import com.eligetunumero.web.reservation.domain.exception.MaxReservationWithDni;
import com.eligetunumero.web.reservation.domain.exception.PendingReservationsExist;
import com.eligetunumero.web.reservation.domain.exception.ReceiptRequired;
import com.eligetunumero.web.reservation.domain.exception.ReservationNotPending;
import com.eligetunumero.web.user.domain.exception.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {

    // 400 - los datos enviados no pasan la validación (@Valid): se devuelve el detalle de cada campo

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public ErrorMessage validation(HttpServletRequest request, MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        return new ErrorMessage(exception.getMessage(), exception.getClass().getSimpleName(), request.getRequestURI(), errors);
    }

    // 502 - para mercado pago y cloudflare error

    @ExceptionHandler(
            ResponseStatusException.class
    )
    public ResponseEntity<ErrorMessage> status(HttpServletRequest r, ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(
                new ErrorMessage(e.getReason(), e.getClass().getSimpleName(), r.getRequestURI(), null));
    }

    // 500 - genericos

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(RuntimeException.class)
    @ResponseBody
    public ErrorMessage errorGenerico(HttpServletRequest request, RuntimeException exception) {

        log.error("Error inesperado en {}", request.getRequestURI(), exception);

        return new ErrorMessage("Error interno del servidor", exception.getClass().getSimpleName(),
                request.getRequestURI(), null);

    }

    // 400 - la petición es incorrecta

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            EmptyFile.class,
            InvalidCreditPlan.class,
            InvalidPrizeImage.class,
            DuplicatedNumbers.class,
            MaxNumbersPerPurchaseExceeded.class,
            ReceiptRequired.class,
            InvalidRequestType.class,
            TextTooLong.class,
            InvalidRaffleParameter.class,
            MissingRequestHeaderException.class,
            MethodArgumentTypeMismatchException.class
    })
    @ResponseBody
    public ErrorMessage badRequest(HttpServletRequest request, Exception exception) {
        return build(request, exception);
    }

    private ErrorMessage build(HttpServletRequest request, Exception exception) {
        return new ErrorMessage(exception.getMessage(), exception.getClass().getSimpleName(), request.getRequestURI(), null);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseBody
    public ErrorMessage jsonInvalido(HttpServletRequest request, HttpMessageNotReadableException exception) {
        return new ErrorMessage("El cuerpo de la petición no es válido", exception.getClass().getSimpleName(),
                request.getRequestURI(), null);
    }

    // 401 - sin sesión válida o firma inválida

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({
            InvalidToken.class,
            InvalidPaymentSignature.class
    })
    @ResponseBody
    public ErrorMessage unauthorized(HttpServletRequest request, RuntimeException exception) {
        return build(request, exception);
    }

    // 402 - sin créditos suficientes

    @ResponseStatus(HttpStatus.PAYMENT_REQUIRED)
    @ExceptionHandler({
            InsufficientCredits.class
    })
    @ResponseBody
    public ErrorMessage paymentRequired(HttpServletRequest request, RuntimeException exception) {
        return build(request, exception);
    }

    // 403 - la cuenta no puede hacer esto

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler({
            UserNotActive.class,
            SupportAccessDenied.class,
            RaffleNotOwnedByUser.class
    })
    @ResponseBody
    public ErrorMessage forbidden(HttpServletRequest request, RuntimeException exception) {
        return build(request, exception);
    }

    // 404 - no existe lo que se pidió

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({
            EntityNotFound.class,
            RaffleNumbersNotFound.class,
            NoRefundablePayments.class
    })
    @ResponseBody
    public ErrorMessage notFound(HttpServletRequest request, RuntimeException exception) {
        return build(request, exception);
    }

    // 409 - el estado actual no permite la acción

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler({
            RaffleNotActive.class,
            RaffleNumberNotAvailable.class,
            ReservationNotPending.class,
            RequestAlreadyResolved.class,
            CreditPurchaseAlreadyProcessed.class,
            UserProfileIncomplete.class,
            UserAlreadyDeactivated.class,
            PendingReservationsExist.class,
            MaxReservationWithDni.class
    })
    @ResponseBody
    public ErrorMessage conflict(HttpServletRequest request, RuntimeException exception) {
        return build(request, exception);
    }

    // 413 - archivo demasiado grande

    @ResponseStatus(HttpStatus.CONTENT_TOO_LARGE)
    @ExceptionHandler({
            FileTooLarge.class,
            MaxUploadSizeExceededException.class
    })
    @ResponseBody
    public ErrorMessage contentTooLarge(HttpServletRequest request, RuntimeException exception) {
        return build(request, exception);
    }

    // 415 - formato de archivo no permitido

    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    @ExceptionHandler({
            UnsupportedFileFormat.class
    })
    @ResponseBody
    public ErrorMessage unsupportedMediaType(HttpServletRequest request, RuntimeException exception) {
        return build(request, exception);
    }

}
