package com.lods.agent.infrastructure.model.tool;

import lombok.*;

/**
 * 内置只读演示工具输入，用于验证模型工具自循环。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class DemoEchoRequest {
    private String text;
}
