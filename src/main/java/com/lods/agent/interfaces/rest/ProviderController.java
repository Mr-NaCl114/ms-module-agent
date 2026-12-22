package com.lods.agent.interfaces.rest;

import com.lods.agent.application.service.provider.ProviderService;
import com.lods.agent.interfaces.assembler.ProviderInterfaceAssembler;
import com.lods.agent.interfaces.model.auth.GatewayPrincipal;
import com.lods.agent.interfaces.GatewayPrincipalResolver;
import com.lods.agent.interfaces.model.provider.ProviderView;
import com.lods.agent.interfaces.model.provider.ProviderDeleteInput;
import com.lods.agent.interfaces.model.provider.ProviderUpdateInput;
import com.lods.agent.interfaces.model.provider.ProviderWriteInput;
import com.lods.agent.interfaces.model.provider.GlobalProviderUpdateInput;
import com.lods.agent.interfaces.model.provider.ProviderWriteRequest;
import com.lods.types.response.BaseResponse;
import com.lods.types.response.DataResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 提供用户 Provider 与管理员全局 Provider 的查询、创建、更新和删除接口。
 * 应用层由 {@link ProviderService} 负责可用范围、配置校验、密钥处理和被引用保护。
 * 核心跳转：HTTP 请求 -> ProviderController -> {@link ProviderService}。
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class ProviderController {

    private final ProviderService providerService;
    private final GatewayPrincipalResolver principalResolver;
    private final ProviderInterfaceAssembler assembler;

    @GetMapping("/providers")
    public DataResponse<List<ProviderView>> list(
            @RequestHeader("X-MS-User-Id") String userId,
            @RequestHeader(value = "X-MS-Subject-Type", required = false) String subjectType,
            @RequestHeader(value = "X-MS-Role-Code", required = false) String roleCode,
            @RequestHeader(value = "X-MS-Permission-Version", required = false) String permissionVersion,
            @RequestHeader(value = "X-MS-Request-Id", required = false) String requestId) {
        GatewayPrincipal principal = principalResolver.resolve(
                userId, subjectType, roleCode, permissionVersion, requestId);
        return DataResponse.success(assembler.toViews(
                providerService.listAvailable(principal.userId())));
    }

    @PostMapping("/providers")
    @ResponseStatus(HttpStatus.CREATED)
    public DataResponse<ProviderView> create(
            @RequestHeader("X-MS-User-Id") String userId,
            @Valid @RequestBody ProviderWriteRequest request) {
        return DataResponse.success(assembler.toView(providerService.createUser(
                assembler.toCommand(new ProviderWriteInput(Long.valueOf(userId), request)))));
    }

    @PutMapping("/providers/{id}")
    public DataResponse<ProviderView> update(
            @RequestHeader("X-MS-User-Id") String userId,
            @PathVariable Long id,
            @Valid @RequestBody ProviderWriteRequest request) {
        return DataResponse.success(assembler.toView(providerService.updateUser(
                assembler.toCommand(new ProviderUpdateInput(Long.valueOf(userId), id, request)))));
    }

    @DeleteMapping("/providers/{id}")
    public BaseResponse delete(@RequestHeader("X-MS-User-Id") String userId,
                               @PathVariable Long id) {
        providerService.deleteUser(assembler.toCommand(
                new ProviderDeleteInput(Long.valueOf(userId), id)));
        return BaseResponse.success();
    }

    @GetMapping("/admin/providers")
    public DataResponse<List<ProviderView>> listGlobal() {
        return DataResponse.success(assembler.toViews(providerService.listGlobal()));
    }

    @PostMapping("/admin/providers")
    @ResponseStatus(HttpStatus.CREATED)
    public DataResponse<ProviderView> createGlobal(@Valid @RequestBody ProviderWriteRequest request) {
        return DataResponse.success(assembler.toView(
                providerService.createGlobal(assembler.toCommand(request))));
    }

    @PutMapping("/admin/providers/{id}")
    public DataResponse<ProviderView> updateGlobal(
            @PathVariable Long id,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody ProviderWriteRequest request) {
        return DataResponse.success(assembler.toView(providerService.updateGlobal(
                assembler.toCommand(new GlobalProviderUpdateInput(id, idempotencyKey, request)))));
    }

    @DeleteMapping("/admin/providers/{id}")
    public BaseResponse deleteGlobal(@PathVariable Long id) {
        providerService.deleteGlobal(id);
        return BaseResponse.success();
    }
}
