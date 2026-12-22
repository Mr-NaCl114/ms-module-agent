package com.lods.agent.interfaces.assembler;

import com.lods.agent.application.model.provider.CreateUserProviderConfigCommand;
import com.lods.agent.application.model.provider.DeleteUserProviderCommand;
import com.lods.agent.application.model.provider.ProviderCredential;
import com.lods.agent.application.model.provider.ProviderResult;
import com.lods.agent.application.model.provider.ProviderWriteCommand;
import com.lods.agent.application.model.provider.UpdateGlobalProviderConfigCommand;
import com.lods.agent.application.model.provider.UpdateUserProviderConfigCommand;
import com.lods.agent.interfaces.model.provider.GlobalProviderUpdateInput;
import com.lods.agent.interfaces.model.provider.ProviderCredentialRequest;
import com.lods.agent.interfaces.model.provider.ProviderDeleteInput;
import com.lods.agent.interfaces.model.provider.ProviderUpdateInput;
import com.lods.agent.interfaces.model.provider.ProviderView;
import com.lods.agent.interfaces.model.provider.ProviderWriteInput;
import com.lods.agent.interfaces.model.provider.ProviderWriteRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProviderInterfaceAssembler {
    @Mapping(target = "provider", source = "request")
    CreateUserProviderConfigCommand toCommand(ProviderWriteInput source);

    @Mapping(target = "provider", source = "request")
    UpdateUserProviderConfigCommand toCommand(ProviderUpdateInput source);

    @Mapping(target = "provider", source = "request")
    UpdateGlobalProviderConfigCommand toCommand(GlobalProviderUpdateInput source);

    DeleteUserProviderCommand toCommand(ProviderDeleteInput source);

    @Mapping(target = "providerCredential", source = "providerKeyEnvelope")
    ProviderWriteCommand toCommand(ProviderWriteRequest source);

    ProviderCredential toCredential(ProviderCredentialRequest source);

    ProviderView toView(ProviderResult source);

    List<ProviderView> toViews(List<ProviderResult> sources);
}
