package com.lods.agent.interfaces.model.turn;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * 提交用户轮次的 HTTP 请求。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class TurnCreateRequest {

    @NotBlank(message = "content 不能为空")
    @Size(max = 20000, message = "content 长度不能超过 20000")
    private String content;
}
