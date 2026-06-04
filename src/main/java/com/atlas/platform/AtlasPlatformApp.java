package com.atlas.platform;

import com.atlas.platform.config.EnvironmentConfig;
import com.atlas.platform.config.Environments;
import com.atlas.platform.stacks.PipelineStack;
import software.amazon.awscdk.App;
import software.amazon.awscdk.Environment;
import software.amazon.awscdk.StackProps;

public class AtlasPlatformApp {
    public static void main(String[] args) {
        App app = new App();

        EnvironmentConfig pipelineEnv = Environments.ENVIRONMENTS.get("beta");

        new PipelineStack(app, "AtlasPlatform-Pipeline", StackProps.builder()
                .env(Environment.builder()
                        .account(pipelineEnv.getAccount())
                        .region(pipelineEnv.getRegion())
                        .build())
                .build());

        app.synth();
    }
}
