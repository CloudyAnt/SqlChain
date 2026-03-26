package cn.itscloudy.sqlchain.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 分页参数
 *
 */
@Getter
@Setter
@ToString
public class PagingParams {
    private static final int FIRST_PAGE_INDEX = 1;

    @NotNull
    @Min(FIRST_PAGE_INDEX)
    @Schema(description = "页下标")
    private Integer page;

    @NotNull
    @Min(1)
    @Schema(description = "页大小")
    private Integer size;

    @JsonIgnore
    public int getFrom() {
        return (page - FIRST_PAGE_INDEX) * size;
    }

    @JsonIgnore
    public int getTo() {
        return getFrom() + size;
    }

    @JsonIgnore
    public boolean isFirstPage() {
        return page == FIRST_PAGE_INDEX;
    }

    public static PagingParams of(int page, int size) {
        PagingParams params = new PagingParams();
        params.setPage(page);
        params.setSize(size);
        return params;
    }
}
