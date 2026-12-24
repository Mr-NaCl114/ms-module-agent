package com.lods.agent.infrastructure.model.tool;

import lombok.*;

import java.util.List;

/**
 * 演示工具统一结构化返回。
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class DemoEchoResponse {
    private boolean success;
    private DemoEchoData data;
    private List<String> warnings;
}
