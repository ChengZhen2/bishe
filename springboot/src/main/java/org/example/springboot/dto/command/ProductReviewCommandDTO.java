package org.example.springboot.dto.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 商品审核命令DTO
 * 
 * @author system
 * @date 2025-01-27
 */
@Data
@Schema(description = "商品审核命令")
public class ProductReviewCommandDTO {

    @Schema(description = "审核结果 1通过 2拒绝", example = "1")
    @NotNull(message = "审核结果不能为空")
    private Integer reviewResult;

    @Schema(description = "审核意见", example = "商品信息完整，审核通过")
    private String reviewComment;
}
