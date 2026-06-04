package com.atlas.platform.constructs;

import software.amazon.awscdk.Duration;
import software.amazon.awscdk.services.cloudwatch.*;
import software.amazon.awscdk.services.cloudwatch.actions.SnsAction;
import software.amazon.awscdk.services.eks.Cluster;
import software.amazon.awscdk.services.sns.Topic;
import software.constructs.Construct;

import java.util.List;
import java.util.Map;

public class MonitoringConstruct extends Construct {

    private final Topic alertTopic;
    private final Dashboard dashboard;

    public MonitoringConstruct(Construct scope, String id, String envName, Cluster cluster) {
        super(scope, id);

        this.alertTopic = Topic.Builder.create(this, "AlertTopic")
                .topicName("atlas-platform-" + envName + "-alerts")
                .displayName("Atlas Platform " + capitalize(envName) + " Alerts")
                .build();

        this.dashboard = Dashboard.Builder.create(this, "Dashboard")
                .dashboardName("atlas-platform-" + envName)
                .build();

        Metric cpuMetric = Metric.Builder.create()
                .namespace("ContainerInsights")
                .metricName("node_cpu_utilization")
                .dimensionsMap(Map.of("ClusterName", cluster.getClusterName()))
                .period(Duration.minutes(5))
                .statistic("Average")
                .build();

        Alarm cpuAlarm = Alarm.Builder.create(this, "ClusterCpuAlarm")
                .alarmName("atlas-" + envName + "-cluster-cpu-high")
                .metric(cpuMetric)
                .threshold(80)
                .evaluationPeriods(3)
                .comparisonOperator(ComparisonOperator.GREATER_THAN_THRESHOLD)
                .build();
        cpuAlarm.addAlarmAction(new SnsAction(this.alertTopic));

        Metric memoryMetric = Metric.Builder.create()
                .namespace("ContainerInsights")
                .metricName("node_memory_utilization")
                .dimensionsMap(Map.of("ClusterName", cluster.getClusterName()))
                .period(Duration.minutes(5))
                .statistic("Average")
                .build();

        Alarm memoryAlarm = Alarm.Builder.create(this, "ClusterMemoryAlarm")
                .alarmName("atlas-" + envName + "-cluster-memory-high")
                .metric(memoryMetric)
                .threshold(80)
                .evaluationPeriods(3)
                .comparisonOperator(ComparisonOperator.GREATER_THAN_THRESHOLD)
                .build();
        memoryAlarm.addAlarmAction(new SnsAction(this.alertTopic));

        this.dashboard.addWidgets(
                GraphWidget.Builder.create()
                        .title("Cluster CPU Utilization")
                        .left(List.of(cpuAlarm.getMetric()))
                        .width(12)
                        .build(),
                GraphWidget.Builder.create()
                        .title("Cluster Memory Utilization")
                        .left(List.of(memoryAlarm.getMetric()))
                        .width(12)
                        .build()
        );
    }

    private static String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    public Topic getAlertTopic() { return alertTopic; }
    public Dashboard getDashboard() { return dashboard; }
}
