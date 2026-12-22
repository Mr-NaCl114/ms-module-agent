package com.lods.agent.application.model.run;

import com.lods.agent.application.model.run.RunEventResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunEventSubscriptionCommand {
    private String runId;
    private Supplier<List<RunEventResult>> replay;
    private Consumer<RunEventResult> consumer;
}
