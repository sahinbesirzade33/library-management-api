package az.abbtech.librarymanagementapi.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
    private static final String START_TIME_ATTRIBUTE =
            RequestLoggingInterceptor.class.getName() + ".START_TIME";

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) {
        request.setAttribute(START_TIME_ATTRIBUTE, System.nanoTime());
        log.info("Incoming request: {} {}", request.getMethod(), request.getRequestURI());
        return true;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception
    ) {
        Object startTimeAttribute = request.getAttribute(START_TIME_ATTRIBUTE);
        if (!(startTimeAttribute instanceof Long startTime)) {
            return;
        }

        long durationMs = (System.nanoTime() - startTime) / 1_000_000;

        log.info(
                "Completed request: {} {} | status={} | duration={} ms",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                durationMs
        );

        if (exception != null) {
            log.warn(
                    "Request processing failed: {} {} | exception={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    exception.getClass().getSimpleName()
            );
        }
    }
}
