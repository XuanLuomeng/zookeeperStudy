package com.cn.case3;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.framework.recipes.locks.InterProcessMutex;
import org.apache.curator.retry.ExponentialBackoffRetry;

/**
 * @author LuoXuanwei
 * @version 1.0
 * @description 通过 curator + zookeeper 实现分布式锁
 * @date 2025/9/15 19:56
 */
public class CuratorLockTest {
    public static void main(String[] args) {
        // 创建分布式锁1
        InterProcessMutex lock1 = new InterProcessMutex(getCuratorFramework(), "/locks");

        // 创建分布式锁2
        InterProcessMutex lock2 = new InterProcessMutex(getCuratorFramework(), "/locks");


        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    lock1.acquire();
                    System.out.println("线程1获取锁成功...");

                    lock1.acquire();
                    System.out.println("线程1获取锁成功...");

                    Thread.sleep(5000);

                    lock1.release();
                    System.out.println("线程1释放锁成功...");

                    lock1.release();
                    System.out.println("线程1释放锁成功...");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    lock2.acquire();
                    System.out.println("线程2获取锁成功...");

                    lock2.acquire();
                    System.out.println("线程2获取锁成功...");

                    Thread.sleep(5000);

                    lock2.release();
                    System.out.println("线程2释放锁成功...");

                    lock2.release();
                    System.out.println("线程2释放锁成功...");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    private static CuratorFramework getCuratorFramework() {

        // 创建重试策略(重试3次，每次3s等待)
        ExponentialBackoffRetry retry = new ExponentialBackoffRetry(3000, 3);

        CuratorFramework client = CuratorFrameworkFactory.builder().connectString("192.168.1.100:2181,192.168.1.101:2181,192.168.1.102:2181")
                .connectionTimeoutMs(3000)
                .sessionTimeoutMs(2000)
                .retryPolicy(retry).build();

        // 启动客户端
        client.start();

        System.out.println("client start...");

        return client;
    }
}
