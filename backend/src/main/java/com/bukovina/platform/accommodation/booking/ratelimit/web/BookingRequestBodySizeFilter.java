package com.bukovina.platform.accommodation.booking.ratelimit.web;

import com.bukovina.platform.accommodation.booking.ratelimit.BookingRateLimitProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class BookingRequestBodySizeFilter extends OncePerRequestFilter {

  private static final String QUOTE_PATH = "/api/booking-quotes";
  private static final String REQUEST_PATH = "/api/booking-requests";
  private static final byte[] TOO_LARGE_RESPONSE =
      "{\"code\":\"REQUEST_BODY_TOO_LARGE\",\"errors\":[],\"currentQuote\":null}"
          .getBytes(StandardCharsets.UTF_8);
  private final BookingRateLimitProperties properties;

  public BookingRequestBodySizeFilter(BookingRateLimitProperties properties) {
    this.properties = properties;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    if (!"POST".equalsIgnoreCase(request.getMethod())) {
      return true;
    }
    String path = request.getRequestURI();
    return !QUOTE_PATH.equals(path) && !REQUEST_PATH.equals(path);
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    int maximum = properties.maxRequestBodyBytes();
    if (request.getContentLengthLong() > maximum) {
      reject(response);
      return;
    }
    byte[] body = request.getInputStream().readNBytes(maximum + 1);
    if (body.length > maximum) {
      reject(response);
      return;
    }
    filterChain.doFilter(new CachedBodyRequest(request, body), response);
  }

  private void reject(HttpServletResponse response) throws IOException {
    response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
    response.setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
    response.setContentLength(TOO_LARGE_RESPONSE.length);
    response.getOutputStream().write(TOO_LARGE_RESPONSE);
  }

  private static final class CachedBodyRequest extends HttpServletRequestWrapper {

    private final byte[] body;

    private CachedBodyRequest(HttpServletRequest request, byte[] body) {
      super(request);
      this.body = body.clone();
    }

    @Override
    public ServletInputStream getInputStream() {
      ByteArrayInputStream input = new ByteArrayInputStream(body);
      return new ServletInputStream() {
        @Override
        public boolean isFinished() {
          return input.available() == 0;
        }

        @Override
        public boolean isReady() {
          return true;
        }

        @Override
        public void setReadListener(ReadListener readListener) {
          throw new UnsupportedOperationException();
        }

        @Override
        public int read() {
          return input.read();
        }
      };
    }

    @Override
    public BufferedReader getReader() {
      Charset charset =
          getCharacterEncoding() == null
              ? StandardCharsets.UTF_8
              : Charset.forName(getCharacterEncoding());
      return new BufferedReader(new InputStreamReader(getInputStream(), charset));
    }
  }
}
