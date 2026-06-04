package com.atlas.platform.constructs;

import com.atlas.platform.config.EnvironmentConfig;
import software.amazon.awscdk.services.ec2.*;
import software.constructs.Construct;

import java.util.List;

public class VpcConstruct extends Construct {

    private final Vpc vpc;

    public VpcConstruct(Construct scope, String id, EnvironmentConfig config) {
        super(scope, id);

        int natGateways = config.isSingleNatGateway() ? 1 : config.getAzs().size();

        this.vpc = Vpc.Builder.create(this, "Vpc")
                .ipAddresses(IpAddresses.cidr(config.getVpcCidr()))
                .availabilityZones(config.getAzs())
                .natGateways(natGateways)
                .subnetConfiguration(List.of(
                        SubnetConfiguration.builder()
                                .name("Private")
                                .subnetType(SubnetType.PRIVATE_WITH_EGRESS)
                                .cidrMask(24)
                                .build(),
                        SubnetConfiguration.builder()
                                .name("Public")
                                .subnetType(SubnetType.PUBLIC)
                                .cidrMask(24)
                                .build()
                ))
                .restrictDefaultSecurityGroup(true)
                .build();
    }

    public Vpc getVpc() { return vpc; }
}
