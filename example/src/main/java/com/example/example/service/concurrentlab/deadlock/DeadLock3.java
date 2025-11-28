package com.example.example.service.concurrentlab.deadlock;

/**
 * 死锁 - 破坏循环等待条件
 */
public class DeadLock3 {
    public static void main(String[] args) {
        Account account1 = new Account(1000, 1);
        Account account2 = new Account(1000, 2);

        Thread t1 = new Thread(new Runnable() {
            @Override
            public void run() {
                account1.fundTransfer(account2, 500);
            }
        });

        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                account2.fundTransfer(account1, 500);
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

    private static class Account {
        private int fund;
        private int id;

        public Account(int fund, int id) {
            this.fund = fund;
            this.id = id;
        }

        void fundTransfer(Account account, int transferMoney) {
            Account account1;
            Account account2;

            if (this.id < account.id) {
                account1 = this;
                account2 = account;
            } else {
                account1 = account;
                account2 = this;
            }

            synchronized (account1) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                synchronized (account2) {
                    this.fund -= transferMoney;
                    account.fund += transferMoney;
                    System.out.println("fundTransfer success");
                }
            }
        }
    }
}
