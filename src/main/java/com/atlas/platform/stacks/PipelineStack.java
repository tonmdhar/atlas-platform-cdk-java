package com.atlas.platform.stacks;

import com.atlas.platform.config.EnvironmentConfig;
import com.atlas.platform.config.Environments;
import com.atlas.platform.stages.AtlasStage;
import software.amazon.awscdk.Environment;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.amazon.awscdk.StageProps;
import software.amazon.awscdk.pipelines.*;
import software.amazon.awscdk.services.iam.PolicyStatement;
import software.constructs.Construct;

import java.util.List;
import java.util.Map;

public class PipelineStack extends Stack {

    public PipelineStack(Construct scope, String id, StackProps props) {
        super(scope, id, props);

        CodePipelineSource source = CodePipelineSource.connection(
                "tonmdhar/atlas-platform-cdk", "main",
                ConnectionSourceOptions.builder()
                        .connectionArn("arn:aws:codeconnections:eu-north-1:619759452722:connection/051d1dcf-f761-4d7e-a1e1-8409f7301ef7")
                        .build());

        CodePipeline pipeline = CodePipeline.Builder.create(this, "Pipeline")
                .pipelineName("AtlasPlatform-Pipeline")
                .synthCodeBuildDefaults(CodeBuildOptions.builder()
                        .rolePolicy(List.of(
                                PolicyStatement.Builder.create()
                                        .actions(List.of("ec2:DescribeAvailabilityZones"))
                                        .resources(List.of("*"))
                                        .build()
                        ))
                        .build())
                .synth(ShellStep.Builder.create("Synth")
                        .input(source)
                        .installCommands(List.of(
                                "npm install -g aws-cdk"
                        ))
                        .commands(List.of(
                                "mvn package -q",
                                "npx cdk synth"
                        ))
                        .build())
                .build();

        // Stage 1: Beta (auto-promote)
        EnvironmentConfig betaConfig = Environments.ENVIRONMENTS.get("beta");
        pipeline.addStage(new AtlasStage(this, "Beta", betaConfig, "beta",
                StageProps.builder()
                        .env(Environment.builder()
                                .account(betaConfig.getAccount())
                                .region(betaConfig.getRegion())
                                .build())
                        .build()));

        // Stage 2: Gamma (auto-promote)
        EnvironmentConfig gammaConfig = Environments.ENVIRONMENTS.get("gamma");
        pipeline.addStage(new AtlasStage(this, "Gamma", gammaConfig, "gamma",
                StageProps.builder()
                        .env(Environment.builder()
                                .account(gammaConfig.getAccount())
                                .region(gammaConfig.getRegion())
                                .build())
                        .build()));

        // Stage 3: Prod (manual approval before deploy)
        EnvironmentConfig prodConfig = Environments.ENVIRONMENTS.get("prod");
        pipeline.addStage(new AtlasStage(this, "Prod", prodConfig, "prod",
                StageProps.builder()
                        .env(Environment.builder()
                                .account(prodConfig.getAccount())
                                .region(prodConfig.getRegion())
                                .build())
                        .build()),
                AddStageOpts.builder()
                        .pre(List.of(new ManualApprovalStep("PromoteToProd")))
                        .build());
    }
}
