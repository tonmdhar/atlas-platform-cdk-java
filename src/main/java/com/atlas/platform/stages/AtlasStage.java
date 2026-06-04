package com.atlas.platform.stages;

import com.atlas.platform.config.EnvironmentConfig;
import com.atlas.platform.stacks.InfraStack;
import software.amazon.awscdk.Stage;
import software.amazon.awscdk.StageProps;
import software.constructs.Construct;

public class AtlasStage extends Stage {

    private final InfraStack infra;

    public AtlasStage(Construct scope, String id, EnvironmentConfig config, String envName, StageProps props) {
        super(scope, id, props);

        this.infra = new InfraStack(this, "Infra", config, envName, null);
    }

    public InfraStack getInfra() { return infra; }
}
