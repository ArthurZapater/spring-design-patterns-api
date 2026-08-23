package one.digitalinnovation.gof.exception;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ClienteNaoEncontradoException.class)
    public ProblemDetail handleClienteNaoEncontrado(ClienteNaoEncontradoException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Cliente não encontrado");
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleJsonMalFormado(HttpMessageNotReadableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "O corpo da requisição não é um JSON válido. Verifique se todas as chaves { } foram fechadas corretamente.");
        problem.setTitle("JSON inválido");
        return problem;
    }

    @ExceptionHandler(FeignException.BadRequest.class)
    public ProblemDetail handleCepInvalido(FeignException.BadRequest ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "CEP inválido. Informe um CEP com 8 dígitos numéricos, sem hífen.");
        problem.setTitle("CEP inválido");
        return problem;
    }

    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleViaCepIndisponivel(FeignException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                "Não foi possível consultar o serviço de CEP (ViaCEP) no momento. Tente novamente mais tarde.");
        problem.setTitle("Serviço de CEP indisponível");
        return problem;
    }
}
