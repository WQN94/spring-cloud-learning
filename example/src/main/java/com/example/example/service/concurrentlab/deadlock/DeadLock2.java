package com.example.example.service.concurrentlab.deadlock;

import java.util.ArrayList;
import java.util.List;

/**
 * 死锁 - 破坏占有且等待的条件
 */
public class DeadLock2 {
    public static void main(String[] args) {
        ResManager resManager = new ResManager();
        Account account1 = new Account(resManager, 1000);
        Account account2 = new Account(resManager, 1000);

        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                account1.fundTransfer(account2, 100);
            }
        });

        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                account2.fundTransfer(account1, 100);
            }
        });

        t1.start();
        t2.start();
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    static class ResManager {
        private List<Account> list = new ArrayList<>();

        synchronized boolean apply(Account res1, Account res2) {
            if (list.contains(res1) || list.contains(res2)) {
                return false;
            }
            return true;
        }

        synchronized void release(Account res1, Account res2) {
            list.remove(res1);
            list.remove(res2);
        }
    }

    static class Account {
        ResManager resManager;
        private int fund;

        public Account(ResManager resManager, int fund) {
            this.resManager = resManager;
            this.fund = fund;
        }

        void fundTransfer(Account account, int transferMoney) {
            while (!resManager.apply(this, account)) {

            }

            try {
                synchronized (this) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                synchronized (account) {
                    this.fund -= transferMoney;
                    account.fund += transferMoney;
                    System.out.println("fundTransfer success");
                }
            } finally {
                resManager.release(this, account);
            }
        }
    }
}
