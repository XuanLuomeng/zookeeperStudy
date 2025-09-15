package com.cn.case1;

import org.apache.zookeeper.*;

import java.io.IOException;

/**
 * @author LuoXuanwei
 * @version 1.0
 * @description TODO
 * @date 2025/9/15 18:07
 */
public class DistributeServer {

    private String connectString = "192.168.1.100:2181,192.168.1.101:2181,192.168.1.102:2181";
    private int sessionTimeout = 2000;
    private ZooKeeper keeper;

    public static void main(String[] args) throws IOException, InterruptedException, KeeperException {
        DistributeServer server = new DistributeServer();

        // 1 获取 zk 连接
        server.getConnect();

        // 2 注册服务器到 zk 集群
        server.register(args[0]);

        // 3 启动业务逻辑
        server.business();

    }

    private void business() throws InterruptedException {
        // 业务流程
        Thread.sleep(Long.MAX_VALUE);
    }

    private void register(String hostname) throws InterruptedException, KeeperException {
        String createName = keeper.create("/servers/" + hostname, hostname.getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL_SEQUENTIAL);
        System.out.println(hostname + " is online...");
    }

    private void getConnect() throws IOException {
        keeper = new ZooKeeper(connectString, sessionTimeout, new Watcher() {
            @Override
            public void process(WatchedEvent event) {

            }
        });
    }
}
