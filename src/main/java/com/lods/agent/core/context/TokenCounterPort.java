package com.lods.agent.core.context;

/**
 * 核心上下文预算所需的 token 估算端口。
 * 核心跳转：上下文预算 -> 模型 tokenizer 适配器。
 */
public interface TokenCounterPort {
    int count(String text);
}
