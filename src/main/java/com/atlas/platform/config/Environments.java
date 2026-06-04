package com.atlas.platform.config;

import java.util.List;
import java.util.Map;

public final class Environments {

    private Environments() {}

    public static final Map<String, EnvironmentConfig> ENVIRONMENTS = Map.of(
            "beta", new EnvironmentConfig(
                    "619759452722", "us-east-1", "10.10.0.0/16",
                    List.of("us-east-1a", "us-east-1b"),
                    List.of("10.10.1.0/24", "10.10.2.0/24"),
                    List.of("10.10.101.0/24", "10.10.102.0/24"),
                    true, List.of("t3.medium"), 2, 3, 1,
                    "atlas-platform-beta"
            ),
            "gamma", new EnvironmentConfig(
                    "619759452722", "us-east-1", "10.20.0.0/16",
                    List.of("us-east-1a", "us-east-1b"),
                    List.of("10.20.1.0/24", "10.20.2.0/24"),
                    List.of("10.20.101.0/24", "10.10.102.0/24"),
                    true, List.of("t3.large"), 2, 3, 1,
                    "atlas-platform-gamma"
            ),
            "prod", new EnvironmentConfig(
                    "619759452722", "us-east-1", "10.30.0.0/16",
                    List.of("us-east-1a", "us-east-1b", "us-east-1c"),
                    List.of("10.30.1.0/24", "10.30.2.0/24", "10.30.3.0/24"),
                    List.of("10.30.101.0/24", "10.30.102.0/24", "10.30.103.0/24"),
                    false, List.of("t3.large"), 3, 6, 3,
                    "atlas-platform-prod"
            )
    );
}
