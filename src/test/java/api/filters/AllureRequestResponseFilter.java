package api.filters;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/** Adds redacted HTTP request and response details to the Allure report. */
public final class AllureRequestResponseFilter implements Filter {
    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpecification,
            FilterContext context) {
        Object requestBody = request.getBody();
        String operation = request.getMethod() + " " + request.getURI();
        attach(operation + " - Request", request.getContentType(), redact(String.valueOf(requestBody)));

        try {
            Response response = context.next(request, responseSpecification);
            attach(operation + " - Response", response.getContentType(), redact(response.asPrettyString()));
            return response;
        } catch (RuntimeException exception) {
            attach(operation + " - Error", "text/plain", exception.toString());
            throw exception;
        }
    }

    private static void attach(String name, String contentType, String content) {
        Allure.addAttachment(name, attachmentMimeType(contentType, content), content);
    }

    private static String attachmentMimeType(String contentType, String content) {
        if (content == null || content.isBlank()) {
            return "text/plain";
        }
        if (contentType != null && contentType.toLowerCase().contains("application/json")) {
            return "application/json";
        }
        return "text/plain";
    }

    private static String redact(String content) {
        return content
                .replaceAll("(?i)(\\\"password\\\"\\s*:\\s*\\\")[^\\\"]*(\\\")", "$1***$2")
                .replaceAll("(?i)(\\\"token\\\"\\s*:\\s*\\\")[^\\\"]*(\\\")", "$1***$2");
    }
}
