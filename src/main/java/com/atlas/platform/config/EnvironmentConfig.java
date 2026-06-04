package com.atlas.platform.config;

import java.util.List;

public class EnvironmentConfig {
    private final String account;
    private final String region;
    private final String vpcCidr;
    private final List<String> azs;
    private final List<String> privateSubnets;
    private final List<String> publicSubnets;
    private final boolean singleNatGateway;
    private final List<String> nodeInstanceTypes;
    private final int nodeDesiredSize;
    private final int nodeMaxSize;
    private final int nodeMinSize;
    private final String clusterName;

    public EnvironmentConfig(String account, String region, String vpcCidr, List<String> azs,
                             List<String> privateSubnets, List<String> publicSubnets,
                             boolean singleNatGateway, List<String> nodeInstanceTypes,
                             int nodeDesiredSize, int nodeMaxSize, int nodeMinSize, String clusterName) {
        this.account = account;
        this.region = region;
        this.vpcCidr = vpcCidr;
        this.azs = azs;
        this.privateSubnets = privateSubnets;
        this.publicSubnets = publicSubnets;
        this.singleNatGateway = singleNatGateway;
        this.nodeInstanceTypes = nodeInstanceTypes;
        this.nodeDesiredSize = nodeDesiredSize;
        this.nodeMaxSize = nodeMaxSize;
        this.nodeMinSize = nodeMinSize;
        this.clusterName = clusterName;
    }

    public String getAccount() { return account; }
    public String getRegion() { return region; }
    public String getVpcCidr() { return vpcCidr; }
    public List<String> getAzs() { return azs; }
    public List<String> getPrivateSubnets() { return privateSubnets; }
    public List<String> getPublicSubnets() { return publicSubnets; }
    public boolean isSingleNatGateway() { return singleNatGateway; }
    public List<String> getNodeInstanceTypes() { return nodeInstanceTypes; }
    public int getNodeDesiredSize() { return nodeDesiredSize; }
    public int getNodeMaxSize() { return nodeMaxSize; }
    public int getNodeMinSize() { return nodeMinSize; }
    public String getClusterName() { return clusterName; }
}
