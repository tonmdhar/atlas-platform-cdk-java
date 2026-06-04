package com.atlas.platform.constructs;

import software.amazon.awscdk.RemovalPolicy;
import software.amazon.awscdk.services.dynamodb.*;
import software.amazon.awscdk.services.ec2.*;
import software.constructs.Construct;

public class DynamoDbConstruct extends Construct {

    private final Table table;
    private final GatewayVpcEndpoint vpcEndpoint;

    public DynamoDbConstruct(Construct scope, String id, String envName, Vpc vpc) {
        super(scope, id);

        this.table = Table.Builder.create(this, "ItemsTable")
                .tableName("atlas-platform-" + envName + "-items")
                .partitionKey(Attribute.builder()
                        .name("id")
                        .type(AttributeType.STRING)
                        .build())
                .billingMode(BillingMode.PAY_PER_REQUEST)
                .removalPolicy("prod".equals(envName) ? RemovalPolicy.RETAIN : RemovalPolicy.DESTROY)
                .build();

        this.vpcEndpoint = vpc.addGatewayEndpoint("DynamoDbEndpoint",
                GatewayVpcEndpointOptions.builder()
                        .service(GatewayVpcEndpointAwsService.DYNAMODB)
                        .build());
    }

    public Table getTable() { return table; }
    public GatewayVpcEndpoint getVpcEndpoint() { return vpcEndpoint; }
}
