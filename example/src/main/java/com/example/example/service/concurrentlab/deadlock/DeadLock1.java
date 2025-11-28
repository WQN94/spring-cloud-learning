package com.example.example.service.concurrentlab.deadlock;

/**
 * 死锁
 */
public class DeadLock1 {
    public static void main(String[] args) {
        Account account1 = new Account(100);
        Account account2 = new Account(100);

        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                account1.fundTransfer(account2, 50);
            }
        });

        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                account2.fundTransfer(account1, 50);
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

    static class Account {
        private int fund;

        public Account(int fund) {
            this.fund = fund;
        }

        void fundTransfer(Account account, int transferMoney) {
            synchronized (this) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                synchronized (account) {
                    this.fund = this.fund - transferMoney;
                    account.fund = account.fund + transferMoney;
                }
            }
        }
    }
}
