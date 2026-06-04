package com.atlas.platform.constructs;

import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.services.eks.Cluster;
import software.amazon.awscdk.services.eks.KubernetesManifest;
import software.amazon.awscdk.services.eks.ServiceAccount;
import software.amazon.awscdk.services.eks.ServiceAccountOptions;
import software.amazon.awscdk.services.secretsmanager.Secret;
import software.constructs.Construct;

public class SecretsConstruct extends Construct {

    private final Secret appSecret;
    private final ServiceAccount serviceAccount;

    public SecretsConstruct(Construct scope, String id, String envName, Cluster cluster, KubernetesManifest namespaceManifest) {
        super(scope, id);

        this.appSecret = Secret.Builder.create(this, "AppSecret")
                .secretName("atlas-platform/" + envName + "/app-config")
                .description("Application secrets for atlas-platform-" + envName)
                .removalPolicy("prod".equals(envName) ? RemovalPolicy.RETAIN : RemovalPolicy.DESTROY)
                .build();

        this.serviceAccount = cluster.addServiceAccount("SecretsServiceAccount",
                ServiceAccountOptions.builder()
                        .name("atlas-secrets-sa")
                        .namespace("atlas")
                        .build());
        this.serviceAccount.getNode().addDependency(namespaceManifest);

        this.appSecret.grantRead(this.serviceAccount);
    }

    public Secret getAppSecret() { return appSecret; }
    public ServiceAccount getServiceAccount() { return serviceAccount; }
}
