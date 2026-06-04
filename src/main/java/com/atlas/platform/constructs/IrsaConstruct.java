package com.atlas.platform.constructs;

import software.amazon.awscdk.services.dynamodb.Table;
import software.amazon.awscdk.services.eks.Cluster;
import software.amazon.awscdk.services.eks.KubernetesManifest;
import software.amazon.awscdk.services.eks.ServiceAccount;
import software.amazon.awscdk.services.eks.ServiceAccountOptions;
import software.constructs.Construct;

public class IrsaConstruct extends Construct {

    private final ServiceAccount serviceAccount;

    public IrsaConstruct(Construct scope, String id, Cluster cluster, Table table, KubernetesManifest namespaceManifest) {
        super(scope, id);

        this.serviceAccount = cluster.addServiceAccount("AtlasApiServiceAccount",
                ServiceAccountOptions.builder()
                        .name("atlas-api-sa")
                        .namespace("atlas")
                        .build());
        this.serviceAccount.getNode().addDependency(namespaceManifest);

        table.grantReadWriteData(this.serviceAccount);
    }

    public ServiceAccount getServiceAccount() { return serviceAccount; }
}
