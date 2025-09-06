package com.caipos.service.actor;

import akka.actor.AbstractActor;
import akka.actor.ActorRef;
import akka.actor.Props;
import akka.cluster.Cluster;
import akka.cluster.ClusterEvent;
import akka.cluster.routing.ClusterRouterPool;
import akka.cluster.routing.ClusterRouterPoolSettings;
import akka.routing.RoundRobinPool;
import com.caipos.entity.tdengine.SensorData;
import com.caipos.entity.tdengine.DeviceStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class DeviceManagerActor extends AbstractActor {

    private final Map<String, ActorRef> deviceActors = new HashMap<>();
    private final ApplicationContext applicationContext;
    private final Cluster cluster;

    public DeviceManagerActor(ApplicationContext context) {
        this.applicationContext = context;
        this.cluster = Cluster.get(getContext().getSystem());
    }

    public static Props props(ApplicationContext context) {
        return Props.create(DeviceManagerActor.class, () -> new DeviceManagerActor(context));
    }

    @Override
    public void preStart() {
        log.info("DeviceManagerActor started");
        cluster.subscribe(self(), ClusterEvent.initialStateAsEvents(), ClusterEvent.MemberEvent.class);

        // 创建集群路由池
        ClusterRouterPool clusterRouterPool = new ClusterRouterPool(
                new RoundRobinPool(5),
                new ClusterRouterPoolSettings(
                        100, // 最大实例数
                        10,  // 路由广播的节点数
                        true, // 允许本地路由
                        ""    // 角色
                )
        );

        // 可以在这里预先创建一些设备Actor或者根据需要动态创建
    }

    @Override
    public void postStop() {
        cluster.unsubscribe(self());
        log.info("DeviceManagerActor stopped");
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
                .match(SensorData.class, this::routeSensorData)
                .match(DeviceStatus.class, this::routeDeviceStatus)
                .match(ControlCommand.class, this::routeControlCommand)
                .match(ClusterEvent.MemberUp.class, this::handleMemberUp)
//                .match(ClusterEvent.MemberRemoved.class, this::handleMemberRemoved)
                .matchAny(this::handleUnknown)
                .build();
    }

    private void routeSensorData(SensorData data) {
        String deviceId = data.getDeviceId();
        ActorRef deviceActor = getOrCreateDeviceActor(deviceId);
        deviceActor.forward(data, getContext());
    }

    private void routeDeviceStatus(DeviceStatus status) {
        String deviceId = status.getDeviceId();
        ActorRef deviceActor = getOrCreateDeviceActor(deviceId);
        deviceActor.forward(status, getContext());
    }

    private void routeControlCommand(ControlCommand command) {
        String deviceId = command.getDeviceId();
        ActorRef deviceActor = getOrCreateDeviceActor(deviceId);
        deviceActor.forward(command, getContext());
    }

    private ActorRef getOrCreateDeviceActor(String deviceId) {
        return deviceActors.computeIfAbsent(deviceId, id -> {
            log.info("Creating DeviceActor for device: {}", id);
            return getContext().actorOf(DeviceActor.props(id, applicationContext), "device-" + id);
        });
    }

    private void handleMemberUp(ClusterEvent.MemberUp member) {
        log.info("Cluster member is up: {}", member.member().address());
    }

//    private void handleMemberRemoved(ClusterEvent.MemberRemoved member, ClusterEvent.PreviousClusterState previousState) {
//        log.info("Cluster member is removed: {}", member.member().address());
//    }

    private void handleUnknown(Object message) {
        log.warn("Received unknown message: {}", message);
    }

    // 控制指令消息
    public static class ControlCommand {
        private String deviceId;
        private String commandId;
        private String command;
        private String param;
        private String operator;

        public ControlCommand(String deviceId, String commandId, String command, String param, String operator) {
            this.deviceId = deviceId;
            this.commandId = commandId;
            this.command = command;
            this.param = param;
            this.operator = operator;
        }

        // getter
        public String getDeviceId() { return deviceId; }
        public String getCommandId() { return commandId; }
        public String getCommand() { return command; }
        public String getParam() { return param; }
        public String getOperator() { return operator; }
    }
}
