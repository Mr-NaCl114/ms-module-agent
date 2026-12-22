package com.lods.agent.interfaces.rest;

import com.lods.agent.application.service.definition.AgentDefinitionService;
import com.lods.agent.interfaces.assembler.AgentDefinitionInterfaceAssembler;
import com.lods.agent.interfaces.model.definition.AgentDefinitionUpdateRequest;
import com.lods.agent.interfaces.model.definition.AgentDefinitionView;
import com.lods.types.response.DataResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供默认 Agent 定义的查询与更新接口。
 * 应用层由 {@link AgentDefinitionService} 负责读取、校验并持久化默认 Agent 配置。
 * 核心跳转：HTTP 请求 -> AgentDefinitionController -> {@link AgentDefinitionService}。
 */
@RestController
@RequestMapping("/api/ai/admin/agent-definition")
@RequiredArgsConstructor
public class AgentDefinitionController {
    private final AgentDefinitionService service;
    private final AgentDefinitionInterfaceAssembler assembler;

    @GetMapping
    public DataResponse<AgentDefinitionView> get() {
        return DataResponse.success(assembler.toView(service.get()));
    }

    @PutMapping
    public DataResponse<AgentDefinitionView> update(
            @Valid @RequestBody AgentDefinitionUpdateRequest request) {
        return DataResponse.success(assembler.toView(
                service.update(assembler.toCommand(request))));
    }
}
