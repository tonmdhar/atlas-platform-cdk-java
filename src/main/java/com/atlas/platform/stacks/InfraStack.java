package com.atlas.platform.stacks;

import com.atlas.platform.config.EnvironmentConfig;
import com.atlas.platform.constructs.*;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;
import software.constructs.Construct;

public class InfraStack extends Stack {

    private final VpcConstruct vpc;
    private final EksConstruct eks;
    private final DynamoDbConstruct dynamodb;
    private final IrsaConstruct irsa;
    private final EcrConstruct ecr;
    private final SecretsConstruct secrets;
    private final MonitoringConstruct monitoring;

    public InfraStack(Construct scope, String id, EnvironmentConfig config, String envName, StackProps props) {
        super(scope, id, props);

        this.vpc = new VpcConstruct(this, "Vpc", config);
        this.eks = new EksConstruct(this, "Eks", config, this.vpc.getVpc());
        this.dynamodb = new DynamoDbConstruct(this, "DynamoDb", envName, this.vpc.getVpc());
        this.irsa = new IrsaConstruct(this, "Irsa", this.eks.getCluster(), this.dynamodb.getTable(), this.eks.getNamespace());
        this.ecr = new EcrConstruct(this, "Ecr", envName);
        this.secrets = new SecretsConstruct(this, "Secrets", envName, this.eks.getCluster(), this.eks.getNamespace());
        this.monitoring = new MonitoringConstruct(this, "Monitoring", envName, this.eks.getCluster());
    }

    public VpcConstruct getVpc() { return vpc; }
    public EksConstruct getEks() { return eks; }
    public DynamoDbConstruct getDynamodb() { return dynamodb; }
    public IrsaConstruct getIrsa() { return irsa; }
    public EcrConstruct getEcr() { return ecr; }
    public SecretsConstruct getSecrets() { return secrets; }
    public MonitoringConstruct getMonitoring() { return monitoring; }
}
