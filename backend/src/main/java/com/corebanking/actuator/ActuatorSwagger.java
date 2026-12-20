package com.corebanking.actuator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Kiểm tra tình trạng hoạt động của backend",
        description = "Endpoint health public để kiểm tra backend có đang hoạt động hay không. "
                + "Các thông tin chi tiết về dependency chỉ hiển thị cho request đã được authorize.")
@ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Backend đang hoạt động",
                content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(example = """
                                {
                                  "status": "UP",
                                  "service": "core-banking-backend",
                                  "timestamp": "2026-12-20T10:00:00Z"
                                }
                                """))),
        @ApiResponse(responseCode = "503", description = "Backend hoặc dependency không sẵn sàng")
})
public @interface ActuatorSwagger {
}
