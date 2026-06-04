package com.atlas.platform.constructs;

import software.amazon.awscdk.Duration;
import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.services.ecr.*;
import software.constructs.Construct;

import java.util.List;

public class EcrConstruct extends Construct {

    private final Repository repository;

    public EcrConstruct(Construct scope, String id, String envName) {
        super(scope, id);

        this.repository = Repository.Builder.create(this, "Repository")
                .repositoryName("atlas-platform-" + envName)
                .removalPolicy("prod".equals(envName) ? RemovalPolicy.RETAIN : RemovalPolicy.DESTROY)
                .emptyOnDelete(!"prod".equals(envName))
                .lifecycleRules(List.of(
                        LifecycleRule.builder()
                                .description("Remove untagged after 1 day")
                                .tagStatus(TagStatus.UNTAGGED)
                                .maxImageAge(Duration.days(1))
                                .rulePriority(1)
                                .build(),
                        LifecycleRule.builder()
                                .description("Keep last 10 images")
                                .maxImageCount(10)
                                .rulePriority(2)
                                .build()
                ))
                .build();
    }

    public Repository getRepository() { return repository; }
}
