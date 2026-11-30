package org.system.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.system.service.Response.ResponseEnum;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Response<T> {
    private String rc;
    private String rm;
    private T data;

    public Response() {
    }

    public Response(String rc, String rm) {
        this.rc = rc;
        this.rm = rm;
        this.data = null;
    }

    public Response(String rc, String rm, T data) {
        this.rc = rc;
        this.rm = rm;
        this.data = data;
    }

    public Response(ResponseEnum re) {
        this.rc = re.getRc();
        this.rm = re.getRm();
        this.data = null;
    }

    public Response(ResponseEnum re, T data) {
        this.rc = re.getRc();
        this.rm = re.getRm();
        this.data = data;
    }

    public static <T> Response<T> of(ResponseEnum re) {
        return new Response<>(re, null);
    }

    public static <T> Response<T> of(ResponseEnum re, T data) {
        return new Response<>(re, data);
    }
}

