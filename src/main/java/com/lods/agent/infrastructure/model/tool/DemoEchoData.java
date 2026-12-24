package com.lods.agent.infrastructure.model.tool;

import lombok.*;

/**
 * 演示工具的结构化数据载荷。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class DemoEchoData {
    private String text;
}
