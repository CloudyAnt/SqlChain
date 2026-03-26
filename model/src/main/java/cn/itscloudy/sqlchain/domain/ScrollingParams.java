package cn.itscloudy.sqlchain.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
public class ScrollingParams {

    @Schema(description = "上次结束位置")
    private Double lastEnd;

    @NotNull
    @Min(1)
    @Schema(description = "页大小", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer size;

    @Override
    public String toString() {
        return " |" + lastEnd + "|-" + size + "-| ";
    }
}
