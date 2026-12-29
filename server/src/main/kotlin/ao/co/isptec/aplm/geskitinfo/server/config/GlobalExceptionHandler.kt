package ao.co.isptec.aplm.geskitinfo.server.config

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

data class ErroBody(
    val codigo: String,
    val mensagem: String,
)

data class ApiError(
    val erro: ErroBody,
)

class ApiException(
    val status: HttpStatus,
    codigo: String,
    mensagem: String,
) : RuntimeException(mensagem) {
    val codigo: String = codigo
}

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ApiException::class)
    fun handleApi(ex: ApiException): ResponseEntity<ApiError> {
        return ResponseEntity
            .status(ex.status)
            .body(ApiError(ErroBody(ex.codigo, ex.message ?: "Erro na operação.")))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentNotValidException::class)
    fun handleCorpoInvalido(ex: Exception): ResponseEntity<ApiError> {
        log.warn("Corpo do pedido inválido: {}", ex.message)
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiError(ErroBody("CAMPOS_INVALIDOS", "O corpo do pedido não é válido.")))
    }

    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception): ResponseEntity<ApiError> {
        log.error("Erro inesperado no servidor", ex)
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiError(ErroBody("ERRO_INTERNO", "Ocorreu um erro inesperado no servidor.")))
    }
}
