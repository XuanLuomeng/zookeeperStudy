package com.cn.case2;

import org.apache.zookeeper.KeeperException;

import java.io.IOException;

/**
 * @author LuoXuanwei
 * @version 1.0
 * @description TODO
 * @date 2025/9/15 19:48
 */
public class DistributedLockTest {
    public static void main(String[] args) throws IOException, InterruptedException, KeeperException {
        final DistributedLock lock = new DistributedLock();

        final DistributedLock lock1 = new DistributedLock();

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    lock.zklock();
                    System.out.println("线程1启动");
                    Thread.sleep(5 * 1000);

                    lock.unZkLock();
                    System.out.println("线程1结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } catch (KeeperException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    lock1.zklock();
                    System.out.println("线程2启动");
                    Thread.sleep(5 * 1000);

                    lock1.unZkLock();
                    System.out.println("线程2结束");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } catch (KeeperException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }
}
