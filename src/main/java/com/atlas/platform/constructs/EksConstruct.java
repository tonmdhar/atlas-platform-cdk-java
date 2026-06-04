package com.atlas.platform.constructs;

import com.atlas.platform.config.EnvironmentConfig;
import software.amazon.awscdk.Size;
import software.amazon.awscdk.cdk.lambdalayer.kubectl.v31.KubectlV31Layer;
import software.amazon.awscdk.services.ec2.*;
import software.amazon.awscdk.services.eks.*;
import software.constructs.Construct;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EksConstruct extends Construct {

    private final Cluster cluster;
    private final KubernetesManifest namespace;
    private final Nodegroup nodegroup;

    public EksConstruct(Construct scope, String id, EnvironmentConfig config, Vpc vpc) {
        super(scope, id);

        this.cluster = Cluster.Builder.create(this, "Cluster")
                .clusterName(config.getClusterName())
                .version(KubernetesVersion.V1_31)
                .kubectlLayer(new KubectlV31Layer(this, "KubectlLayer"))
                .vpc(vpc)
                .vpcSubnets(List.of(SubnetSelection.builder()
                        .subnetType(SubnetType.PRIVATE_WITH_EGRESS)
                        .build()))
                .endpointAccess(EndpointAccess.PRIVATE)
                .defaultCapacity(0)
                .authenticationMode(AuthenticationMode.API_AND_CONFIG_MAP)
                .kubectlMemory(Size.mebibytes(512))
                .build();

        this.namespace = cluster.addManifest("AtlasNamespace",
                Map.of(
                        "apiVersion", "v1",
                        "kind", "Namespace",
                        "metadata", Map.of("name", "atlas")
                ));

        List<InstanceType> instanceTypes = config.getNodeInstanceTypes().stream()
                .map(InstanceType::new)
                .collect(Collectors.toList());

        this.nodegroup = cluster.addNodegroupCapacity("ManagedNodeGroup",
                NodegroupOptions.builder()
                        .instanceTypes(instanceTypes)
                        .desiredSize(config.getNodeDesiredSize())
                        .maxSize(config.getNodeMaxSize())
                        .minSize(config.getNodeMinSize())
                        .subnets(SubnetSelection.builder()
                                .subnetType(SubnetType.PRIVATE_WITH_EGRESS)
                                .build())
                        .build());
    }

    public Cluster getCluster() { return cluster; }
    public KubernetesManifest getNamespace() { return namespace; }
    public Nodegroup getNodegroup() { return nodegroup; }
}
