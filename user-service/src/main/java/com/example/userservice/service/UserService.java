package com.example.userservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.lock.DistributedLock;
import com.example.common.utils.RedisUtil;
import com.example.userservice.entity.TestUser;
import com.example.userservice.entity.User;
import com.example.userservice.mapper.UserMapper;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {
    // 模拟数据库
//    private Map<Long, Map<String, Object>> userDatabase = new HashMap<>();
    private Map<Long, TestUser> userDatabase = new HashMap<>();

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private UserMapper userMapper;

    @Value("${cache.user.timeout:300}")
    private long cacheTimeout;

    private static final Long CACHE_TIMEOUT = 300L; //5分钟

    public UserService() {
        // 初始化测试数据
        // TODO study:(2025-11-10 16:31) 创建的是不可变Map，不能调用 putAll() 方法。
        /*userDatabase.put(1L, Map.of("id", 1, "name", "张三", "age", 25, "email", "zhangsan@example.com"));
        userDatabase.put(2L, Map.of("id", 2, "name", "李四", "age", 30, "email", "lisi@example.com"));
        userDatabase.put(3L, Map.of("id", 3, "name", "王五", "age", 28, "email", "wangwu@example.com"));*/
        // 初始化测试数据 - 使用可变的HashMap
        // TODO study:(2025-11-11) 又遇到了序列化后无法反序列化的问题，通过创建 User 实体来解决
        /*userDatabase.put(1L, new HashMap<String, Object>() {{
            put("id", 1);
            put("name", "张三");
            put("age", 25);
            put("email", "zhangsan@example.com");
        }});
        userDatabase.put(2L, new HashMap<String, Object>() {{
            put("id", 2);
            put("name", "李四");
            put("age", 30);
            put("email", "lisi@example.com");
        }});
        userDatabase.put(3L, new HashMap<String, Object>() {{
            put("id", 3);
            put("name", "王五");
            put("age", 28);
            put("email", "wangwu@example.com");
        }});*/
        // 初始化测试数据 - 使用 User 实体
        userDatabase.put(1L, new TestUser(1L, "张三", 25, "zhangsan@example.com"));
        userDatabase.put(2L, new TestUser(2L, "李四", 30, "lisi@example.com"));
        userDatabase.put(3L, new TestUser(3L, "王五", 28, "wangwu@example.com"));
    }

    /**
     * 获取用户信息(模拟数据库数据) - 带缓存
     * @param id
     * @return
     */
    /*public TestUser getUserById(Long id) {
        String cacheKey = "user" + id;

        // 1.先从缓存获取
        Object cachedUser = redisUtil.get(cacheKey);
        if (cachedUser != null) {
            System.out.println("从缓存获取用户: " + id);
            return (TestUser) cachedUser;
        }

        // 2.缓存不存在，从数据库获取
        TestUser user = userDatabase.get(id);
        if (user != null) {
            // 3.写入缓存
            redisUtil.set(cacheKey, user, cacheTimeout, TimeUnit.SECONDS);
            System.out.println("从数据库获取用户并写入缓存: " + id);
        }
        return user;
    }*/

    /**
     * 获取用户信息(连接数据库读取数据) - 带缓存
     * TODO MyBatis-Plus study
     * @param id
     * @return
     */
    public User getUserById(Long id) {
        String cacheKey = "user" + id;

        // 1.先从缓存获取
        Object cachedUser = redisUtil.get(cacheKey);
        if (cachedUser != null) {
            System.out.println("从缓存获取用户: " + id);
            return (User) cachedUser;
        }

        // 2.缓存不存在，从数据库获取
        User user = userMapper.selectById(id);
        if (user != null && user.getDeleted() == 0) {
            // 3.写入缓存
            redisUtil.set(cacheKey, user, cacheTimeout, TimeUnit.SECONDS);
            System.out.println("从数据库获取用户并写入缓存: " + id);
        }
        return user;
    }

    /**
     * 根据用户名获取用户
     * TODO MyBatis-Plus study
     * @param username
     * @return
     */
    public User getUserByUserName(String username) {
        return userMapper.selectByUsername(username);
    }

    /**
     * 分页查询用户列表
     * TODO MyBatis-Plus study
     * @param pageNum
     * @param pageSize
     * @param params
     * @return
     */
    public IPage<User> getUserPage(Integer pageNum, Integer pageSize, Map<String, Object> params) {
        Page<User> page = new Page<>(pageNum, pageSize);
        return userMapper.selectUserPage(page, params);
    }

    /**
     * 根据年龄范围查询用户
     * TODO MyBatis-Plus study
     * @param minAge
     * @param maxAge
     * @return
     */
    public List<User> getUsersByAgeRange(Integer minAge, Integer maxAge) {
        return userMapper.selectByAgeRange(minAge, maxAge);
    }

    /**
     * 创建用户
     * TODO MyBatis-Plus study
     *
     * @param user
     * @return
     */
    @Transactional
    public boolean createUser(User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            return false;
        }

        int result = userMapper.insert(user);
        return result > 0;
    }

    /**
     * 更新用户信息（模拟数据库数据，并未连接数据库） - 更新缓存
     * @param id
     * @param userInfo
     * @return
     */
    public TestUser updateUser(Long id, TestUser userInfo) {
        String cacheKey = "user" + id;
        String lockKey = "user_update_lock:" + id;

        RLock lock = null;
        try {
            // 获取分布式锁，防止缓存击穿
            lock = distributedLock.lock(lockKey, 10);

            //更新数据库
            if (userDatabase.containsKey(id)) {
                TestUser existingUser = userDatabase.get(id);
                // TODO study:(2025-11-10 16:31) Map.of() 创建的是不可变Map，不能调用 putAll() 方法。
//                existingUser.putAll(userInfo);
                // 更新字段
                if (userInfo.getName() != null) {
                    existingUser.setName(userInfo.getName());
                }
                if (userInfo.getAge() != null) {
                    existingUser.setAge(userInfo.getAge());
                }
                if (userInfo.getEmail() != null) {
                    existingUser.setEmail(userInfo.getEmail());
                }

                userDatabase.put(id, existingUser);

                //更新缓存
                redisUtil.set(cacheKey, existingUser, cacheTimeout, TimeUnit.SECONDS);
                System.out.println("更新用户并刷新缓存: " + id);

                return existingUser;
            }
            return null;

        } finally {
            // 释放锁
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }

    /**
     * 更新用户信息（连接数据库） - 带分布式锁和缓存更新
     * TODO MyBatis-Plus study
     * @param id
     * @param user
     * @return
     */
    @Transactional
    public boolean updateUser(Long id, User user) {
        String cacheKey = "user:" + id;
        String lockKey = "user_update_lock:" + id;

        RLock lock = null;
        try {
            // 获取分布式锁，防止缓存击穿
            lock = distributedLock.lock(lockKey, 10);

            //更新数据库
            user.setId(id);
            int result = userMapper.updateById(user);

            if (result > 0) {
                // 更新缓存
                User updateUser = userMapper.selectById(id);
                redisUtil.set(cacheKey, updateUser, cacheTimeout, TimeUnit.SECONDS);
                System.out.println("更新用户并刷新缓存：" + id);
                return true;
            }

            return false;

        } finally {
            // 释放锁
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }

    /**
     * 删除用户（连接数据库，逻辑删除） - 删除缓存
     * TODO MyBatis-Plus study
     * @param id
     * @return
     */
    @Transactional
    public boolean deleteUser(Long id) {
        String cacheKey = "user:" + id;
        String lockKey = "user_delete_lock:" + id;

        RLock lock = null;
        try {
            lock = distributedLock.lock(lockKey, 10);

            // 删除数据库记录（模拟数据库数据，并未连接数据库）
            /*TestUser removeUser = userDatabase.remove(id);
            if (removeUser != null) {
                // 删除缓存
                redisUtil.delete(cacheKey);
                System.out.println("删除用户并清除缓存: " + id);
                return true;
            }*/
            // 逻辑删除（连接数据库）
            int result = userMapper.deleteById(id);

            if (result > 0) {
                // 删除缓存
                redisUtil.delete(cacheKey);
                System.out.println("删除用户并清除缓存: " + id);
                return true;
            }

            return false;

        } finally {
            // 释放锁
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }

    /**
     * 批量插入用户（测试事务）
     * TODO MyBatis-Plus study
     * @param users
     * @return
     */
    @Transactional
    public boolean batchCreateUsers(List<User> users) {
        for (User user : users) {
            // 检查用户名是否已存在
            User existingUser = userMapper.selectByUsername(user.getUsername());
            if (existingUser != null) {
                throw new RuntimeException("用户名已存在：" + user.getUsername());
            }
            userMapper.insert(user);
        }
        return true;
    }

    /**
     * 条件查询示例（数据库连接）
     * TODO MyBatis-Plus study  Lambda 表达式
     * @param query
     * @return
     */
    public List<User> queryUsers(User query) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getStatus() != null, User::getStatus, query.getStatus())
                .like(query.getStatus() != null, User::getUsername, query.getUsername())
                .like(query.getEmail() != null, User::getEmail, query.getEmail())
                .ge(query.getAge() != null, User::getAge, query.getAge())
                .eq(User::getDeleted, 0)
                .orderByDesc(User::getCreateTime);

        return userMapper.selectList(wrapper);
    }

    /**
     * 更新用户状态
     * TODO MyBatis-Plus study
     * @param id
     * @param status
     * @return
     */
    @Transactional
    public boolean updateUserStatus(Long id, Integer status) {
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, id)
                .set(User::getStatus, status);

        int result = userMapper.update(null, wrapper);

        if (result > 0) {
            // 清除缓存
            String cacheKey = "user:" + id;
            redisUtil.delete(cacheKey);
            return true;
        }
        return false;
    }

    /**
     * 获取用户年龄分布
     * TODO MyBatis-Plus study
     * @return
     */
    public List<Map<String, Object>> getAgeDistribution() {
        return userMapper.selectAgeDistribution();
    }

    /**
     * 分布式锁测试 - 秒杀场景模拟
     * @param productId
     * @param quantity
     * @return
     */
    public String secKillProduct(Long productId, Integer quantity) {
        String lockKey = "sec_kill_lock:" + productId;
        String stockKey = "product_stock:" + productId;

        // 初始化库存
        if (!redisUtil.hasKey(stockKey)) {
            redisUtil.set(stockKey, 100); //初始化库存 100
        }
        RLock lock = null;
        try {
            // 尝试获取锁，等待 3秒，锁有效期 10秒
            boolean locked = distributedLock.tryLock(lockKey, 3, 10);
            if (!locked) {
                return "系统繁忙，请稍后重试";
            }

            // 获取当前库存
            Integer currentStock = (Integer) redisUtil.get(stockKey);
            if (currentStock == null || currentStock < quantity) {
                return "库存不足";
            }

            // 模拟业务处理时间 TODO study 该方法需要抛出 InterruptedException 异常
            Thread.sleep(100);

            // 扣件库存
            int newStock = currentStock - quantity;
            redisUtil.set(stockKey, newStock);

            return "秒杀成功！剩余库存：" + newStock;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "系统异常";
        } finally {
            distributedLock.unLock(lockKey);
        }
    }

    /**
     * 清除用户缓存
     * @param id
     */
    public void clearUserCache(Long id) {
        String cacheKey = "user:" + id;
        redisUtil.delete(cacheKey);
        System.out.println("清除用户缓存: " + id);
    }

    /**
     * 获取所有用户 - 带缓存
     * @return
     */
    public Map<Long, TestUser> getAllUsers() {
        String cacheKey = "user:all";

        Object cacheUsers = redisUtil.get(cacheKey);
        if (cacheUsers != null) {
            System.out.println("从缓存获取所有用户");
            return (Map<Long, TestUser>)  cacheUsers;
        }

        // 模拟数据库查询耗时
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


        HashMap<Long, TestUser> users = new HashMap<>(userDatabase);
        redisUtil.set(cacheKey, users, cacheTimeout, TimeUnit.SECONDS);
        System.out.println("从数据库获取所有用户并写入缓存");

        return users;
    }

}
