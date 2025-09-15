package com.cn.case2;

import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * @author LuoXuanwei
 * @version 1.0
 * @description TODO
 * @date 2025/9/15 19:25
 */
public class DistributedLock {

    private String connectionString = "192.168.1.100:2181,192.168.1.101:2181,192.168.1.102:2181";
    private int sessionTimeout = 2000;
    private ZooKeeper zooKeeper;

    private CountDownLatch connectLatch = new CountDownLatch(1);
    private CountDownLatch waitLatch = new CountDownLatch(1);

    private String waitPath;
    private String currentNode;

    public DistributedLock() throws IOException, InterruptedException, KeeperException {
        // 获取链接
        zooKeeper = new ZooKeeper(connectionString, sessionTimeout, new Watcher() {
            @Override
            public void process(WatchedEvent event) {
                // connectLatch 如果连接上 zk 可以释放
                if (event.getState() == Event.KeeperState.SyncConnected){
                    connectLatch.countDown();
                }

                // waitLatch 需要释放
                if (event.getType() == Event.EventType.NodeDeleted && event.getPath().equals(waitPath)){
                    waitLatch.countDown();
                }
            }
        });

        // 等待zk正常连接后，往下走程序
        connectLatch.await();

        // 根据根节点/locks是否存在
        Stat stat = zooKeeper.exists("/locks", false);

        if (stat == null){
            // 创建一个根节点
            zooKeeper.create("/locks", "locks".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
        }
    }

    // 对zk加锁
    public void zklock() throws InterruptedException, KeeperException {
        // 创建对应的临时带序号节点
        currentNode = zooKeeper.create("/locks/lock-", null, ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL_SEQUENTIAL);

        // 判断创建的节点是否是最小的序号节点，如果是获取到锁；如果不是，监听他序号前一个节点
        List<String> children = zooKeeper.getChildren("/locks", false);

        // 如果 children 只有一个值，则表示当前节点是锁的拥有者；否则，判断当前节点是否是children的第一个节点
        if (children.size() == 1){
            // 获取锁
            zooKeeper.delete(currentNode, -1);
            return;
        }else {
            Collections.sort(children);

            // 获取节点名称
            String thisNode = currentNode.substring("/locks/".length());

            // 通过 lock-0000000000 获取该节点在children集合的位置
            int index = children.indexOf(thisNode);

            // 判断
            if (index == -1){
                // 节点不存在
                System.out.println("节点不存在");
            }else if (index == 0){
                // 获取锁

                return;
            }else {
                // 监听前一个节点
                waitPath = "/locks/" + children.get(index - 1);
                zooKeeper.getData(waitPath, true, null);

                // 等待监听
                waitLatch.await();
                return;
            }
        }
    }

    // 解锁
    public void unZkLock() throws InterruptedException, KeeperException {
        // 删除节点
        zooKeeper.delete(currentNode, -1);
    }
}
