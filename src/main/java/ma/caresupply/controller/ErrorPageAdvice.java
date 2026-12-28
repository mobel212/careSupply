package ma.caresupply.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ErrorPageAdvice {

    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(IllegalStateException exception, Model model,
                                     HttpServletResponse response) {
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        String message = exception.getMessage();
        if (message != null) {
            message = message.lines().findFirst().orElse("").trim();
        }
        model.addAttribute("errorMessage", message);
        return "error/500";
    }
}
