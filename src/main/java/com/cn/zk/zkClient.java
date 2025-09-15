package com.cn.zk;

import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

/**
 * @author LuoXuanwei
 * @version 1.0
 * @description TODO
 * @date 2025/9/15 17:40
 */
public class zkClient {

    // zeekeeper 集群地址(内容中不能有空格)
    private String connectString = "192.168.1.100:2181,192.168.1.101:2181,192.168.1.102:2181";

    private int sessionTimeout = 2000;
    private ZooKeeper zkClient;

    @Before
    public void init() throws IOException {
         zkClient = new ZooKeeper(connectString, sessionTimeout, new Watcher() {
            @Override
            public void process(WatchedEvent watchedEvent) {
                // 监听事件
//                System.out.println("--------- zookeeper client start ---------");
//                List<String> children = null;
//                try {
//                    children = zkClient.getChildren("/", true);
//                } catch (KeeperException e) {
//                    throw new RuntimeException(e);
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//                for(String child : children){
//                    System.out.println(child);
//                }
            }
        });
    }

    @Test
    public void create() throws Exception {
        String nodeCreated = zkClient.create("/cn", "Xuanyang.avi".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
    }

    @Test
    public void getChildren() throws InterruptedException, KeeperException {
        List<String> children = zkClient.getChildren("/", true);
        for(String child : children){
            System.out.println(child);
        }
    }

    @Test
    public void exist() throws InterruptedException, KeeperException {
        Stat stat = zkClient.exists("/cn", false);
        System.out.println(stat==null?"not exist" : "exist");
    }

}
